package com.liink.expedition.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.liink.expedition.ui.MenuScreen;

/** Shared ApplicationListener across desktop (Steam) and Android. */
public class PulpExpeditionGame extends Game {
  public SpriteBatch batch;
  public ShapeRenderer shapes;
  public BitmapFont font;

  @Override
  public void create() {
    batch = new SpriteBatch();
    shapes = new ShapeRenderer();
    font = new BitmapFont();
    font.getData().setScale(1.15f);
    setScreen(new MenuScreen(this));
  }

  @Override
  public void dispose() {
    if (screen != null) {
      screen.dispose();
    }
    batch.dispose();
    shapes.dispose();
    font.dispose();
  }

  public void log(String message) {
    Gdx.app.log("PulpExpedition", message);
  }
}
