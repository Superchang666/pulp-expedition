package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.liink.expedition.app.PulpExpeditionGame;

public class MenuScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;

  private final PulpExpeditionGame game;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();

  private final float buttonX = 440f;
  private final float buttonY = 300f;
  private final float buttonW = 400f;
  private final float buttonH = 72f;

  public MenuScreen(PulpExpeditionGame game) {
    this.game = game;
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(new InputAdapter() {
      @Override
      public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        viewport.unproject(touch.set(screenX, screenY, 0));
        if (touch.x >= buttonX && touch.x <= buttonX + buttonW
            && touch.y >= buttonY && touch.y <= buttonY + buttonH) {
          game.setScreen(new CombatScreen(game));
          return true;
        }
        return false;
      }
    });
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
    game.shapes.end();

    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.draw(game.batch, "PULP EXPEDITION", 470, 520);
    game.font.draw(game.batch, "Pathway-like tactics MVP (libGDX)", 430, 470);
    game.font.draw(game.batch, "Steam desktop + Android ready", 455, 440);
    game.font.draw(game.batch, "START SKIRMISH", 555, 345);
    game.font.draw(game.batch, "Click / tap the button", 520, 240);
    game.batch.end();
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
