package com.liink.expedition.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.liink.expedition.i18n.Text;
import com.liink.expedition.ui.MenuScreen;

/** Shared ApplicationListener across desktop (Steam) and Android. */
public class PulpExpeditionGame extends Game {
  public SpriteBatch batch;
  public ShapeRenderer shapes;
  public BitmapFont font;
  public Text text;

  private FreeTypeFontGenerator fontGenerator;

  @Override
  public void create() {
    batch = new SpriteBatch();
    shapes = new ShapeRenderer();
    text = new Text();
    createUiFont();
    MenuScreen menu = new MenuScreen(this);
    setScreen(menu);
    if ("1".equals(System.getenv("PULP_SCREENSHOT"))
        || "true".equalsIgnoreCase(System.getProperty("pulp.screenshot", ""))) {
      menu.armDocScreenshot(1.0f);
    }
    Gdx.app.log("PulpExpedition", "UI language=" + text.language() + " title=" + text.get("menu.title"));
  }

  private void createUiFont() {
    if (fontGenerator != null) {
      fontGenerator.dispose();
    }
    FreeTypeFontGenerator.setMaxTextureSize(2048);
    fontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/WenQuanYiMicroHei.ttf"));
    FreeTypeFontGenerator.FreeTypeFontParameter parameter =
        new FreeTypeFontGenerator.FreeTypeFontParameter();
    parameter.size = 22;
    parameter.color = Color.WHITE;
    parameter.minFilter = TextureFilter.Linear;
    parameter.magFilter = TextureFilter.Linear;
    // Generate glyphs when first drawn — supports full CJK without huge startup packs.
    parameter.incremental = true;
    font = fontGenerator.generateFont(parameter);
    font.setUseIntegerPositions(true);
    font.setColor(Color.WHITE);
  }

  public void rebuildFont() {
    if (font != null) {
      font.dispose();
      font = null;
    }
    createUiFont();
  }

  @Override
  public void dispose() {
    if (screen != null) {
      screen.dispose();
    }
    batch.dispose();
    shapes.dispose();
    if (font != null) {
      font.dispose();
    }
    if (fontGenerator != null) {
      fontGenerator.dispose();
    }
  }

  public void log(String message) {
    Gdx.app.log("PulpExpedition", message);
  }
}
