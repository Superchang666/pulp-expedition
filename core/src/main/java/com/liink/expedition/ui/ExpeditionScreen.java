package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.liink.expedition.app.PulpExpeditionGame;
import com.liink.expedition.event.EventCatalog;
import com.liink.expedition.event.StoryEvent;
import com.liink.expedition.expedition.ExpeditionNode;
import com.liink.expedition.expedition.ExpeditionRun;
import com.liink.expedition.expedition.NodeType;
import com.liink.expedition.meta.CrewMember;

/** Pathway-like desert route: spend fuel to travel nodes into events/combat. */
public class ExpeditionScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;
  private static final float NODE_R = 28f;
  private static final float KIT_X = 980f;
  private static final float KIT_Y = 64f;
  private static final float KIT_W = 260f;
  private static final float KIT_H = 48f;

  private final PulpExpeditionGame game;
  private final ExpeditionRun run;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();
  private String statusKey = "expedition.hint";
  private String statusDetail = "";
  private float screenshotIn = -1f;

  public ExpeditionScreen(PulpExpeditionGame game) {
    this.game = game;
    this.run = game.session.run;
  }

  /** One-shot capture for docs (set env PULP_SCREENSHOT=1). */
  public void armDocScreenshot(float delaySeconds) {
    screenshotIn = delaySeconds;
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(
        new InputAdapter() {
          @Override
          public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            viewport.unproject(touch.set(screenX, screenY, 0));
            handleClick(touch.x, touch.y);
            return true;
          }

          @Override
          public boolean keyDown(int keycode) {
            if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK) {
              returnToCamp();
              return true;
            }
            return false;
          }
        });
    refreshStatus();
  }

  private void refreshStatus() {
    if (run.state.runWon) {
      statusKey = "expedition.won";
    } else if (run.state.runLost) {
      statusKey = "expedition.lost";
    } else if (run.mustFinishCombat()) {
      statusKey = "expedition.must_fight";
    } else if (run.isStranded()) {
      statusKey = "expedition.stranded";
    }
  }

  private void returnToCamp() {
    if (run.state.runWon) {
      game.session.settleWin();
    } else {
      game.session.settleLoss();
    }
    game.setScreen(new CampScreen(game));
  }

  private void handleClick(float x, float y) {
    if (run.state.runWon || run.state.runLost || run.isStranded()) {
      returnToCamp();
      return;
    }
    if (x >= KIT_X && x <= KIT_X + KIT_W && y >= KIT_Y && y <= KIT_Y + KIT_H) {
      String key = run.useMedkit();
      statusKey = key;
      statusDetail = "";
      if ("expedition.healed".equals(key)) {
        statusDetail = "";
      }
      return;
    }
    for (ExpeditionNode node : run.map.all()) {
      float dx = x - node.x;
      float dy = y - node.y;
      if (dx * dx + dy * dy <= NODE_R * NODE_R) {
        tryTravel(node);
        return;
      }
    }
  }

  private void tryTravel(ExpeditionNode node) {
    if (node.id.equals(run.currentNodeId)) {
      if (node.type == NodeType.COMBAT && !node.resolved) {
        openCombat(node);
        return;
      }
      statusKey = "expedition.already_here";
      statusDetail = "";
      return;
    }
    if (run.mustFinishCombat()) {
      statusKey = "expedition.must_fight";
      statusDetail = "";
      return;
    }
    if (!run.canTravelTo(node)) {
      ExpeditionNode here = run.current();
      if (run.isStranded()) {
        statusKey = "expedition.stranded";
      } else if (here == null || !here.links.contains(node.id)) {
        statusKey = "expedition.not_linked";
      } else {
        statusKey = "expedition.no_fuel";
      }
      statusDetail = "";
      return;
    }
    run.travelTo(node);
    statusDetail = "";
    if (node.resolved && node.type != NodeType.EXIT) {
      statusKey = "expedition.visited";
      return;
    }
    switch (node.type) {
      case COMBAT:
        openCombat(node);
        break;
      case EVENT:
        StoryEvent event = EventCatalog.byId(node.eventId);
        if (event != null) {
          game.setScreen(new EventScreen(game, event));
        } else {
          node.resolved = true;
          statusKey = "expedition.visited";
        }
        break;
      case EXIT:
        node.resolved = true;
        run.state.runWon = true;
        run.state.runActive = false;
        run.state.lastResult = "extract";
        statusKey = "expedition.won";
        break;
      case SCOUT:
        run.state.fuel += 3;
        run.healAll(2);
        node.resolved = true;
        statusKey = "expedition.cache";
        break;
      case START:
      default:
        node.resolved = true;
        statusKey = "expedition.visited";
        break;
    }
  }

  private void openCombat(ExpeditionNode node) {
    run.nextCombatTier = node.combatTier;
    game.setScreen(new CombatScreen(game, true));
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.10f, 0.12f, 0.10f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    viewport.apply();
    camera.update();

    game.shapes.setProjectionMatrix(camera.combined);
    game.shapes.begin(ShapeRenderer.ShapeType.Filled);
    // Links
    game.shapes.setColor(0.35f, 0.38f, 0.32f, 1f);
    for (ExpeditionNode node : run.map.all()) {
      for (String toId : node.links) {
        if (node.id.compareTo(toId) < 0) {
          ExpeditionNode other = run.map.get(toId);
          game.shapes.rectLine(node.x, node.y, other.x, other.y, 4f);
        }
      }
    }
    game.shapes.setColor(0.79f, 0.58f, 0.29f, 1f);
    game.shapes.rect(KIT_X, KIT_Y, KIT_W, KIT_H);
    for (ExpeditionNode node : run.map.all()) {
      colorFor(node);
      game.shapes.circle(node.x, node.y, NODE_R);
      if (node.id.equals(run.currentNodeId)) {
        game.shapes.setColor(0.95f, 0.85f, 0.25f, 1f);
        game.shapes.circle(node.x, node.y, NODE_R + 8f);
        colorFor(node);
        game.shapes.circle(node.x, node.y, NODE_R);
      }
    }
    game.shapes.end();

    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.setColor(Color.WHITE);
    game.font.draw(game.batch, game.text.get("expedition.title"), 40, 690);
    game.font.draw(
        game.batch,
        game.text.format("expedition.hud", run.state.fuel, run.state.gold, run.livingCount()),
        40,
        655);
    game.font.draw(
        game.batch,
        game.text.format("expedition.kit_hud", run.state.medkits, run.state.seed % 10000),
        40,
        628);
    game.font.draw(game.batch, game.text.get(statusKey) + statusDetail, 40, 592);
    game.font.draw(game.batch, game.text.get("expedition.controls"), 40, 36);
    game.font.draw(game.batch, game.text.format("expedition.medkit", run.state.medkits), KIT_X + 16, KIT_Y + 32);
    float crewY = 700f;
    game.font.draw(game.batch, game.text.get("camp.crew"), 1020, crewY);
    crewY -= 28f;
    for (CrewMember member : run.party) {
      String line =
          member.alive
              ? game.text.format(
                  "expedition.party_line", game.text.get(member.nameKey), member.hp, member.maxHp)
              : game.text.format("expedition.party_down", game.text.get(member.nameKey));
      game.font.draw(game.batch, line, 1020, crewY);
      crewY -= 26f;
    }

    for (ExpeditionNode node : run.map.all()) {
      String label = game.text.get(node.titleKey);
      game.font.draw(game.batch, label, node.x - 40, node.y + 48);
      if (node.fuelCost > 0) {
        game.font.draw(game.batch, "-" + node.fuelCost, node.x - 12, node.y - 8);
      }
    }
    game.batch.end();

    if (screenshotIn >= 0f) {
      screenshotIn -= delta;
      if (screenshotIn < 0f) {
        saveScreenshot();
      }
    }
  }

  private void saveScreenshot() {
    byte[] pixels =
        ScreenUtils.getFrameBufferPixels(
            0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight(), true);
    Pixmap pixmap =
        new Pixmap(
            Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight(),
            Pixmap.Format.RGBA8888);
    BufferUtils.copy(pixels, 0, pixmap.getPixels(), pixels.length);
    PixmapIO.writePNG(Gdx.files.local("../docs/screenshots/04-expedition.png"), pixmap);
    pixmap.dispose();
    Gdx.app.log("ExpeditionScreen", "Wrote screenshot 04-expedition.png");
    if ("1".equals(System.getenv("PULP_SCREENSHOT"))
        || "true".equalsIgnoreCase(System.getProperty("pulp.screenshot", ""))) {
      Gdx.app.exit();
    }
  }

  private void colorFor(ExpeditionNode node) {
    switch (node.type) {
      case START:
        game.shapes.setColor(0.30f, 0.55f, 0.40f, 1f);
        break;
      case COMBAT:
        game.shapes.setColor(0.75f, 0.28f, 0.22f, 1f);
        break;
      case EVENT:
        game.shapes.setColor(0.30f, 0.45f, 0.75f, 1f);
        break;
      case EXIT:
        game.shapes.setColor(0.80f, 0.65f, 0.25f, 1f);
        break;
      case SCOUT:
        game.shapes.setColor(0.40f, 0.62f, 0.38f, 1f);
        break;
      default:
        game.shapes.setColor(0.45f, 0.45f, 0.45f, 1f);
        break;
    }
  }

  @Override
  public void resize(int width, int height) {
    viewport.update(width, height, true);
  }

  @Override
  public void hide() {
    Gdx.input.setInputProcessor(null);
  }
}
