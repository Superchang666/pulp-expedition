package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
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
import com.liink.expedition.meta.CampaignProfile;
import com.liink.expedition.meta.CrewMember;
import com.liink.expedition.meta.CrewRoster;

/** Between-run camp: bank gold, buy medkits, recruit, then depart. */
public class CampScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;

  private final PulpExpeditionGame game;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();
  private String statusKey = "camp.hint";
  private float screenshotIn = -1f;

  private final float buttonX = 760f;
  private final float buttonW = 420f;
  private final float buttonH = 64f;

  public CampScreen(PulpExpeditionGame game) {
    this.game = game;
  }

  public void armDocScreenshot(float delaySeconds) {
    screenshotIn = delaySeconds;
  }

  @Override
  public void show() {
    if (game.session.showLastResult) {
      statusKey = game.session.lastRunWon ? "camp.summary_win" : "camp.summary_loss";
    }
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
              game.setScreen(new MenuScreen(game));
              return true;
            }
            if (keycode == Input.Keys.ENTER || keycode == Input.Keys.SPACE) {
              depart();
              return true;
            }
            return false;
          }
        });
  }

  private void handleClick(float x, float y) {
    if (hit(x, y, 480f)) {
      depart();
      return;
    }
    if (hit(x, y, 380f)) {
      if (game.session.campaign.buyMedkit()) {
        statusKey = "camp.bought_kit";
      } else {
        statusKey = "camp.need_gold";
      }
      return;
    }
    if (hit(x, y, 280f)) {
      if (game.session.campaign.ottoRecruited) {
        statusKey = "camp.recruited";
      } else if (game.session.campaign.recruitOtto()) {
        statusKey = "camp.hired";
      } else {
        statusKey = "camp.need_gold";
      }
      return;
    }
    if (hit(x, y, 160f)) {
      game.setScreen(new MenuScreen(game));
    }
  }

  private boolean hit(float x, float y, float buttonY) {
    return x >= buttonX && x <= buttonX + buttonW && y >= buttonY && y <= buttonY + buttonH;
  }

  private void depart() {
    game.session.showLastResult = false;
    game.session.beginNewRun(System.currentTimeMillis());
    game.setScreen(new ExpeditionScreen(game));
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.09f, 0.11f, 0.10f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    viewport.apply();
    camera.update();

    game.shapes.setProjectionMatrix(camera.combined);
    game.shapes.begin(ShapeRenderer.ShapeType.Filled);
    game.shapes.setColor(0.79f, 0.58f, 0.29f, 1f);
    game.shapes.rect(buttonX, 480f, buttonW, buttonH);
    game.shapes.setColor(0.28f, 0.38f, 0.32f, 1f);
    game.shapes.rect(buttonX, 380f, buttonW, buttonH);
    game.shapes.rect(buttonX, 280f, buttonW, buttonH);
    game.shapes.setColor(0.22f, 0.24f, 0.26f, 1f);
    game.shapes.rect(buttonX, 160f, buttonW, buttonH);
    game.shapes.end();

    CampaignProfile campaign = game.session.campaign;
    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.setColor(1f, 1f, 1f, 1f);
    game.font.draw(game.batch, game.text.get("camp.title"), 80, 670);
    game.font.draw(game.batch, game.text.format("camp.gold", campaign.gold), 80, 600);
    game.font.draw(game.batch, game.text.format("camp.medkits", campaign.medkits), 80, 560);
    game.font.draw(
        game.batch, game.text.format("camp.record", campaign.wins, campaign.losses), 80, 520);
    game.font.draw(game.batch, game.text.get("camp.crew"), 80, 460);
    float y = 420f;
    for (CrewMember member : CrewRoster.forRun(campaign.ottoRecruited)) {
      game.font.draw(
          game.batch,
          game.text.format("camp.crew_line", game.text.get(member.nameKey), member.maxHp, member.attackRange),
          80,
          y);
      y -= 32f;
    }
    String status =
        "camp.summary_win".equals(statusKey) || "camp.summary_loss".equals(statusKey)
            ? game.text.format(statusKey, game.session.lastDeltaGold)
            : game.text.get(statusKey);
    game.font.draw(game.batch, status, 80, 120);

    game.font.draw(game.batch, game.text.get("camp.depart"), buttonX + 24, 522);
    game.font.draw(
        game.batch,
        game.text.format("camp.buy_kit", CampaignProfile.MEDKIT_PRICE),
        buttonX + 24,
        422);
    String recruit =
        campaign.ottoRecruited
            ? game.text.get("camp.recruited")
            : game.text.format("camp.recruit", CampaignProfile.RECRUIT_PRICE);
    game.font.draw(game.batch, recruit, buttonX + 24, 322);
    game.font.draw(game.batch, game.text.get("camp.back"), buttonX + 24, 202);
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
    PixmapIO.writePNG(Gdx.files.local("../docs/screenshots/05-camp.png"), pixmap);
    pixmap.dispose();
    Gdx.app.log("CampScreen", "Wrote screenshot 05-camp.png");
    if ("1".equals(System.getenv("PULP_SCREENSHOT"))
        || "true".equalsIgnoreCase(System.getProperty("pulp.screenshot", ""))) {
      game.session.showLastResult = false;
      game.session.beginNewRun(1L);
      ExpeditionScreen expedition = new ExpeditionScreen(game);
      game.setScreen(expedition);
      expedition.armDocScreenshot(0.6f);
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
