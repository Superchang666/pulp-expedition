package com.liink.expedition.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.liink.expedition.combat.CombatBoard;
import com.liink.expedition.combat.CombatController;
import com.liink.expedition.combat.GridMap;
import com.liink.expedition.combat.GridPathfinder;
import com.liink.expedition.combat.Team;
import com.liink.expedition.combat.TileType;
import com.liink.expedition.combat.Unit;
import java.util.Set;

public class CombatScreen extends ScreenAdapter {
  private static final float TILE = 56f;
  private static final float ORIGIN_X = 80f;
  private static final float ORIGIN_Y = 100f;
  private static final float WORLD_W = 1280f;
  private static final float WORLD_H = 720f;

  private final PulpExpeditionGame game;
  private final boolean partOfExpedition;
  private final OrthographicCamera camera = new OrthographicCamera();
  private final Viewport viewport = new FitViewport(WORLD_W, WORLD_H, camera);
  private final Vector3 touch = new Vector3();
  private final CombatController combat;

  private final float endTurnX = 980f;
  private final float endTurnY = 40f;
  private final float endTurnW = 220f;
  private final float endTurnH = 48f;

  public CombatScreen(PulpExpeditionGame game) {
    this(game, false);
  }

  public CombatScreen(PulpExpeditionGame game, boolean partOfExpedition) {
    this.game = game;
    this.partOfExpedition = partOfExpedition;
    if (partOfExpedition && game.session.run != null) {
      this.combat = new CombatController(CombatBoard.encounter(game.session.run, game.text), game.text);
    } else {
      this.combat = new CombatController(CombatBoard.demoSkirmish(), game.text);
    }
  }

  private void syncParty() {
    if (game.session.run == null) {
      return;
    }
    for (Unit unit : combat.board.units) {
      if (unit.team == Team.PLAYER) {
        game.session.run.applyCombatant(unit.id, unit.hp, unit.alive);
      }
    }
  }

  private void leaveCombat() {
    if (partOfExpedition && game.session.run != null) {
      syncParty();
      if (combat.phase == CombatController.Phase.VICTORY) {
        int tier = Math.max(0, game.session.run.nextCombatTier);
        game.session.run.state.addLoot(12 + tier * 8);
        if (tier >= 2) {
          game.session.run.state.medkits++;
        }
        if (game.session.run.current() != null) {
          game.session.run.current().resolved = true;
        }
        game.session.run.state.lastResult = "combat_win";
        game.setScreen(new ExpeditionScreen(game));
        return;
      }
      if (combat.phase == CombatController.Phase.DEFEAT || game.session.run.livingCount() <= 0) {
        game.session.run.state.runLost = true;
        game.session.run.state.runActive = false;
        game.session.run.state.lastResult = "combat_lose";
        game.setScreen(new ExpeditionScreen(game));
        return;
      }
      // Esc mid-fight: retreat to the same node and retry after healing.
      game.setScreen(new ExpeditionScreen(game));
      return;
    }
    game.setScreen(new MenuScreen(game));
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(new InputAdapter() {
      @Override
      public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        viewport.unproject(touch.set(screenX, screenY, 0));
        handleClick(touch.x, touch.y);
        return true;
      }

      @Override
      public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK) {
          leaveCombat();
          return true;
        }
        if (keycode == Input.Keys.SPACE || keycode == Input.Keys.ENTER) {
          if (combat.phase == CombatController.Phase.VICTORY
              || combat.phase == CombatController.Phase.DEFEAT) {
            leaveCombat();
          } else {
            combat.endPlayerTurn();
          }
          return true;
        }
        if (keycode == Input.Keys.E) {
          combat.endSelectedTurn();
          return true;
        }
        return false;
      }
    });
  }

  private void handleClick(float worldX, float worldY) {
    if (combat.phase == CombatController.Phase.VICTORY
        || combat.phase == CombatController.Phase.DEFEAT) {
      leaveCombat();
      return;
    }
    if (worldX >= endTurnX && worldX <= endTurnX + endTurnW
        && worldY >= endTurnY && worldY <= endTurnY + endTurnH) {
      combat.endPlayerTurn();
      return;
    }

    int gx = (int) Math.floor((worldX - ORIGIN_X) / TILE);
    int gy = (int) Math.floor((worldY - ORIGIN_Y) / TILE);
    GridMap map = combat.board.map;
    if (!map.inBounds(gx, gy)) {
      return;
    }

    Unit clicked = combat.board.unitAt(gx, gy);
    if (clicked != null && clicked.team == Team.PLAYER) {
      combat.selectUnit(clicked);
      return;
    }
    if (combat.selected != null && clicked != null && clicked.team == Team.ENEMY) {
      combat.tryShoot(clicked);
      return;
    }
    if (combat.selected != null) {
      combat.tryMove(gx, gy);
    }
  }

  @Override
  public void render(float delta) {
    Gdx.gl.glClearColor(0.05f, 0.08f, 0.07f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    viewport.apply();
    camera.update();

    game.shapes.setProjectionMatrix(camera.combined);
    game.shapes.begin(ShapeRenderer.ShapeType.Filled);
    drawMap();
    drawHighlights();
    drawUnits();
    game.shapes.setColor(0.79f, 0.58f, 0.29f, 1f);
    game.shapes.rect(endTurnX, endTurnY, endTurnW, endTurnH);
    game.shapes.end();

    game.batch.setProjectionMatrix(camera.combined);
    game.batch.begin();
    game.font.setColor(Color.WHITE);
    game.font.draw(game.batch, game.text.get("combat.title") + " — " + combat.status, 40, 690);
    game.font.draw(game.batch, game.text.get("combat.hint"), 40, 660);
    game.font.draw(game.batch, game.text.get("combat.end_turn"), endTurnX + 40, endTurnY + 30);

    float logY = 620;
    for (String line : combat.recentLog(8)) {
      game.font.draw(game.batch, line, 780, logY);
      logY -= 22;
    }

    for (Unit u : combat.board.units) {
      if (!u.alive) {
        continue;
      }
      float px = ORIGIN_X + u.x * TILE + 6;
      float py = ORIGIN_Y + u.y * TILE + TILE - 8;
      game.font.draw(game.batch, u.name.substring(0, Math.min(3, u.name.length())) + " " + u.hp, px, py);
    }

    if (combat.phase == CombatController.Phase.VICTORY
        || combat.phase == CombatController.Phase.DEFEAT) {
      float oldScaleX = game.font.getData().scaleX;
      float oldScaleY = game.font.getData().scaleY;
      game.font.getData().setScale(1.8f);
      game.font.draw(
          game.batch,
          combat.status + "  " + game.text.get("combat.click_continue"),
          320,
          380);
      game.font.getData().setScale(oldScaleX, oldScaleY);
    }
    game.batch.end();
  }

  private void drawMap() {
    GridMap map = combat.board.map;
    for (int y = 0; y < map.height; y++) {
      for (int x = 0; x < map.width; x++) {
        TileType tile = map.get(x, y);
        switch (tile) {
          case WALL:
            game.shapes.setColor(0.18f, 0.2f, 0.22f, 1f);
            break;
          case HALF_COVER:
            game.shapes.setColor(0.35f, 0.42f, 0.28f, 1f);
            break;
          case FULL_COVER:
            game.shapes.setColor(0.28f, 0.36f, 0.22f, 1f);
            break;
          default:
            boolean checker = ((x + y) & 1) == 0;
            game.shapes.setColor(checker ? 0.22f : 0.20f, checker ? 0.28f : 0.26f, 0.24f, 1f);
            break;
        }
        game.shapes.rect(ORIGIN_X + x * TILE, ORIGIN_Y + y * TILE, TILE - 2, TILE - 2);
      }
    }
  }

  private void drawHighlights() {
    if (combat.selected == null) {
      return;
    }
    Set<GridPathfinder.Point> moves = combat.moveTargets();
    game.shapes.setColor(0.2f, 0.55f, 0.85f, 0.45f);
    for (GridPathfinder.Point p : moves) {
      game.shapes.rect(ORIGIN_X + p.x * TILE, ORIGIN_Y + p.y * TILE, TILE - 2, TILE - 2);
    }
    for (Unit enemy : combat.shootTargets()) {
      game.shapes.setColor(0.85f, 0.25f, 0.2f, 0.45f);
      game.shapes.rect(ORIGIN_X + enemy.x * TILE, ORIGIN_Y + enemy.y * TILE, TILE - 2, TILE - 2);
    }
    game.shapes.setColor(0.95f, 0.85f, 0.2f, 0.55f);
    game.shapes.rect(
        ORIGIN_X + combat.selected.x * TILE,
        ORIGIN_Y + combat.selected.y * TILE,
        TILE - 2,
        TILE - 2);
  }

  private void drawUnits() {
    for (Unit u : combat.board.units) {
      if (!u.alive) {
        continue;
      }
      if (u.team == Team.PLAYER) {
        game.shapes.setColor(0.25f, 0.55f, 0.95f, 1f);
      } else {
        game.shapes.setColor(0.85f, 0.28f, 0.22f, 1f);
      }
      float cx = ORIGIN_X + u.x * TILE + TILE * 0.5f - 1;
      float cy = ORIGIN_Y + u.y * TILE + TILE * 0.5f - 1;
      game.shapes.circle(cx, cy, 16f);
      game.shapes.setColor(0.95f, 0.9f, 0.4f, 1f);
      for (int i = 0; i < u.actionPoints; i++) {
        game.shapes.circle(cx - 10 + i * 10, cy - 22, 3.5f);
      }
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
