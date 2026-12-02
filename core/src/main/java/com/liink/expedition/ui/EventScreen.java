package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.liink.expedition.app.PulpExpeditionGame;
import com.liink.expedition.event.EventOption;
import com.liink.expedition.event.StoryEvent;
import com.liink.expedition.expedition.ExpeditionRun;
import java.util.ArrayList;
import java.util.List;

public class EventScreen extends ScreenAdapter {
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;

  private final PulpExpeditionGame game;
  private final StoryEvent event;
  private final ExpeditionRun run;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();
  private final List<float[]> optionRects = new ArrayList<>();
  private String resultText = "";
  private boolean resolved;
  private boolean combatNext;

  public EventScreen(PulpExpeditionGame game, StoryEvent event) {
    this.game = game;
    this.event = event;
    this.run = game.session.run;
  }

  @Override
  public void show() {
    optionRects.clear();
    float y = 320f;
    for (int i = 0; i < event.options.size(); i++) {
      optionRects.add(new float[] {140f, y - i * 70f, 1000f, 56f});
    }
    Gdx.input.setInputProcessor(
        new InputAdapter() {
          @Override
          public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            viewport.unproject(touch.set(screenX, screenY, 0));
            if (resolved) {
              continueAfterResult();
              return true;
            }
            for (int i = 0; i < optionRects.size(); i++) {
              float[] r = optionRects.get(i);
              if (touch.x >= r[0] && touch.x <= r[0] + r[2] && touch.y >= r[1] && touch.y <= r[1] + r[3]) {
                applyOption(event.options.get(i));
                return true;
              }
            }
            return false;
          }
        });
  }

  private void applyOption(EventOption option) {
    if (option.goldDelta < 0 && run.state.gold + option.goldDelta < 0) {
      resultText = game.text.get("event.need_gold");
      resolved = true;
      combatNext = false;
      return;
    }
    if (option.medkitDelta < 0 && run.state.medkits + option.medkitDelta < 0) {
      resultText = game.text.get("event.need_medkit");
      resolved = true;
      combatNext = false;
      return;
    }
    run.state.fuel = Math.max(0, run.state.fuel + option.fuelDelta);
    run.state.gold += option.goldDelta;
    run.state.medkits += option.medkitDelta;
    run.healAll(option.healAmount);
    if (run.current() != null) {
      run.current().resolved = true;
    }
    resultText = game.text.get(option.resultKey);
    resolved = true;
    combatNext = option.startCombat;
    if (combatNext) {
      int tier = run.current() == null ? 1 : run.current().combatTier;
      run.nextCombatTier = Math.max(1, tier);
    }
  }

  private void continueAfterResult() {
    if (combatNext) {
      game.setScreen(new CombatScreen(game, true));
      return;
    }
    game.setScreen(new ExpeditionScreen(game));
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.07f, 0.09f, 0.11f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    viewport.apply();
    camera.update();

    game.shapes.setProjectionMatrix(camera.combined);
    game.shapes.begin(ShapeRenderer.ShapeType.Filled);
    game.shapes.setColor(0.16f, 0.18f, 0.22f, 1f);
    game.shapes.rect(100, 120, 1080, 520);
    if (!resolved) {
      for (float[] r : optionRects) {
        game.shapes.setColor(0.79f, 0.58f, 0.29f, 1f);
        game.shapes.rect(r[0], r[1], r[2], r[3]);
      }
    } else {
      game.shapes.setColor(0.30f, 0.50f, 0.40f, 1f);
      game.shapes.rect(140, 160, 1000, 56);
    }
    game.shapes.end();

    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.setColor(Color.WHITE);
    game.font.draw(game.batch, game.text.get(event.titleKey), 140, 600);
    game.font.draw(game.batch, game.text.get(event.bodyKey), 140, 560);
    game.font.draw(
        game.batch,
        game.text.format("expedition.hud", run.state.fuel, run.state.gold, run.livingCount()),
        140,
        520);

    if (!resolved) {
      for (int i = 0; i < event.options.size(); i++) {
        float[] r = optionRects.get(i);
        game.font.draw(game.batch, game.text.get(event.options.get(i).labelKey), r[0] + 24, r[1] + 36);
      }
    } else {
      game.font.draw(game.batch, resultText, 160, 280);
      game.font.draw(
          game.batch,
          game.text.get(combatNext ? "event.continue_combat" : "event.continue"),
          160,
          196);
    }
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
