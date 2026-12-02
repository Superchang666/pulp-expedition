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

/** Pathway-like desert route: spend fuel to travel nodes into events/combat. */
public class ExpeditionScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;
  private static final float NODE_R = 28f;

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
              abandonToMenu();
              return true;
            }
            return false;
          }
        });
    if (run.state.runWon) {
      statusKey = "expedition.won";
    } else if (run.state.runLost) {
      statusKey = "expedition.lost";
    }
  }

  private void abandonToMenu() {
    game.session.clear();
    game.setScreen(new MenuScreen(game));
  }

  private void handleClick(float x, float y) {
    if (run.state.runWon || run.state.runLost) {
      abandonToMenu();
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
      statusKey = "expedition.already_here";
      statusDetail = "";
      return;
    }
    if (!run.canTravelTo(node)) {
      ExpeditionNode here = run.current();
      if (here == null || !here.links.contains(node.id)) {
        statusKey = "expedition.not_linked";
      } else {
        statusKey = "expedition.no_fuel";
      }
      statusDetail = "";
      return;
    }
    run.travelTo(node);
    statusDetail = "";
    switch (node.type) {
      case COMBAT:
        game.setScreen(new CombatScreen(game, true));
        break;
      case EVENT:
        StoryEvent event = EventCatalog.forNode(node.id);
        if (event != null) {
          game.setScreen(new EventScreen(game, event));
        } else {
          statusKey = "expedition.visited";
        }
        break;
      case EXIT:
        run.state.runWon = true;
        run.state.runActive = false;
        run.state.lastResult = "extract";
        statusKey = "expedition.won";
        break;
      case SCOUT:
      case START:
      default:
        statusKey = "expedition.visited";
        break;
    }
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
        game.text.format("expedition.hud", run.state.fuel, run.state.gold, run.state.partySize),
        40,
        655);
    game.font.draw(game.batch, game.text.get(statusKey) + statusDetail, 40, 620);
    game.font.draw(game.batch, game.text.get("expedition.controls"), 40, 40);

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
