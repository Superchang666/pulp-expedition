package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.liink.expedition.app.PulpExpeditionGame;
import com.liink.expedition.i18n.GameLanguages;

public class MenuScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;

  private final PulpExpeditionGame game;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();
  private float screenshotIn = -1f;

  private final float buttonX = 440f;
  private final float buttonY = 300f;
  private final float buttonW = 400f;
  private final float buttonH = 72f;

  private final float langEnX = 440f;
  private final float langZhX = 660f;
  private final float langY = 180f;
  private final float langW = 180f;
  private final float langH = 48f;

  public MenuScreen(PulpExpeditionGame game) {
    this.game = game;
  }

  /** One-shot capture for docs (set env PULP_SCREENSHOT=1). */
  public void armDocScreenshot(float delaySeconds) {
    screenshotIn = delaySeconds;
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(new InputAdapter() {
      @Override
      public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        viewport.unproject(touch.set(screenX, screenY, 0));
        if (hit(touch.x, touch.y, buttonX, buttonY, buttonW, buttonH)) {
          game.session.beginNewRun();
          game.setScreen(new ExpeditionScreen(game));
          return true;
        }
        if (hit(touch.x, touch.y, langEnX, langY, langW, langH)) {
          setLanguage(GameLanguages.ENGLISH);
          return true;
        }
        if (hit(touch.x, touch.y, langZhX, langY, langW, langH)) {
          setLanguage(GameLanguages.CHINESE_SIMPLIFIED);
          return true;
        }
        return false;
      }
    });
  }

  private void setLanguage(GameLanguages language) {
    if (game.text.language() == language) {
      return;
    }
    game.text.setLanguage(language);
    // Font already incremental; no rebuild required, but keep glyphs warm.
  }

  private static boolean hit(float x, float y, float bx, float by, float bw, float bh) {
    return x >= bx && x <= bx + bw && y >= by && y <= by + bh;
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.08f, 0.12f, 0.11f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    viewport.apply();
    camera.update();

    game.shapes.setProjectionMatrix(camera.combined);
    game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
    game.shapes.setColor(0.79f, 0.58f, 0.29f, 1f);
    game.shapes.rect(buttonX, buttonY, buttonW, buttonH);

    drawLangButton(GameLanguages.ENGLISH, langEnX);
    drawLangButton(GameLanguages.CHINESE_SIMPLIFIED, langZhX);
    game.shapes.end();

    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.setColor(1f, 1f, 1f, 1f);
    game.font.draw(game.batch, game.text.get("menu.title"), 470, 520);
    game.font.draw(game.batch, game.text.get("menu.tagline"), 400, 470);
    game.font.draw(game.batch, game.text.get("menu.platforms"), 430, 440);
    game.font.draw(game.batch, game.text.get("menu.start"), 520, 345);
    game.font.draw(game.batch, game.text.get("menu.hint"), 500, 280);
    game.font.draw(game.batch, game.text.get("menu.lang"), 440, 245);
    game.font.draw(game.batch, game.text.get("menu.lang.en"), langEnX + 40, langY + 32);
    game.font.draw(game.batch, game.text.get("menu.lang.zh"), langZhX + 55, langY + 32);
    game.batch.end();

    if (screenshotIn >= 0f) {
      screenshotIn -= delta;
      if (screenshotIn < 0f) {
        saveScreenshot();
      }
    }
  }

  private void saveScreenshot() {
    byte[] pixels = ScreenUtils.getFrameBufferPixels(
        0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight(), true);
    Pixmap pixmap =
        new Pixmap(
            Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight(),
            Pixmap.Format.RGBA8888);
    BufferUtils.copy(pixels, 0, pixmap.getPixels(), pixels.length);
    String name =
        game.text.language() == GameLanguages.CHINESE_SIMPLIFIED
            ? "menu-zh.png"
            : "menu-en.png";
    PixmapIO.writePNG(Gdx.files.local("../docs/screenshots/" + name), pixmap);
    pixmap.dispose();
    Gdx.app.log("MenuScreen", "Wrote screenshot " + name + " title=" + game.text.get("menu.title"));
    // Continue doc capture into the expedition map.
    if ("1".equals(System.getenv("PULP_SCREENSHOT"))
        || "true".equalsIgnoreCase(System.getProperty("pulp.screenshot", ""))) {
      game.session.beginNewRun();
      ExpeditionScreen expedition = new ExpeditionScreen(game);
      game.setScreen(expedition);
      expedition.armDocScreenshot(0.8f);
    }
  }

  private void drawLangButton(GameLanguages language, float x) {
    boolean selected = game.text.language() == language;
    if (selected) {
      game.shapes.setColor(0.35f, 0.55f, 0.45f, 1f);
    } else {
      game.shapes.setColor(0.22f, 0.28f, 0.26f, 1f);
    }
    game.shapes.rect(x, langY, langW, langH);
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
