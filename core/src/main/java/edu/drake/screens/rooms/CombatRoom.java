package edu.drake.screens.rooms;

import java.util.HashMap;
import java.util.Map.Entry;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar.ProgressBarStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;

import edu.drake.Enemy;
import edu.drake.Entity;
import edu.drake.Main;
import edu.drake.Player;
import edu.drake.game.CombatData;
import edu.drake.game.CombatInstance;

public class CombatRoom extends Room {
    private CombatData combatData;
    private CombatInstance instance;
    private CombatState state = CombatState.IN_COMBAT;
    private Table combatLog;
    private Table playerChoices;
    private HashMap<Entity, ProgressBar> hpBars;
    private ProgressBar mpBar;
    private float timeUntilNextAction = 0;
    private boolean combatStarted = false;
    private String playerChoice;
    private boolean waitingForPlayerChoice = false;

    public CombatRoom(Main game, boolean noIncrement) {
        super(game, noIncrement);
        combatData = (CombatData) game.getRun().getCurrent();
        if (combatData == null) {
            throw new IllegalStateException();
        }
        if (!combatData.isInitialized()) {
            combatData.populateEnemies(player.getLevel(), game);
        }
        instance = new CombatInstance(player, combatData.getEnemies());
        hpBars = new HashMap<>();
        if (combatData.isCompleted()) {
            state = CombatState.SELECTING_REWARDS;
            refreshUI();
        }
        combatLog = new Table(uiSkin);
        playerChoices = new Table(uiSkin);
        playerChoices.setBackground("buttonOver");
        playerChoices.row();
        TextButton startCombat = new TextButton("Start Combat", uiSkin);
        startCombat.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                combatStarted = true;
                waitForEnemies();
                instance.displayTurnOrder(combatLog);
            }
        });
        playerChoices.add(startCombat).center().minSize(300, 120);
        playerChoice = null;
        
    }

    public void waitForEnemies() {
        playerChoices.clearChildren();
        playerChoices.row();
        playerChoices.add(new Label("Waiting for Enemy Actions", uiSkin.get("white", LabelStyle.class))).center();
    }

    public void showPlayerChoices() {
        playerChoices.clearChildren();
        playerChoices.row();
        TextButton sk = new TextButton("Skill", uiSkin);
        sk.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                
            }
        });
        TextButton atk = new TextButton("Attack", uiSkin);
        atk.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                
            }
        });
        TextButton it = new TextButton("Item", uiSkin);
        it.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                
            }
        });
        if (player.getInventory().isEmpty()) {
            it.setDisabled(true);
        }
        TextButton an = new TextButton("Analyze", uiSkin);
        an.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                for (Entity combatant : instance.getAllCombatants()) {
                    if (combatant.getType().equals("enemy")) {
                        CombatInstance.appendToCombatLog(combatLog, combatant.toString());
                    }
                }
            }
        });
        TextButton gu = new TextButton("Guard", uiSkin);
        gu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                playerChoice = "guard";
            }
        });
        Table col1 = new Table(uiSkin);
        col1.row();
        col1.add(sk).minSize(300, 80).pad(5);
        col1.row();
        col1.add(it).minSize(300, 80).pad(5);
        col1.row();
        col1.add(atk).minSize(300, 80).pad(5);
        Table col2 = new Table(uiSkin);
        col2.row();
        col2.add(an).minSize(300, 120).pad(5);
        col2.row();
        col2.add(gu).minSize(300, 120).pad(5);
        playerChoices.add(col1);
        playerChoices.add(col2);
    }

    public Table buildEntityDisplay(Entity entity, int alignment) {
        Table entityRoot = new Table(uiSkin);
        entityRoot.setBackground("buttonOver");
        entityRoot.row();
        entityRoot.add(new Label(entity.getName(), uiSkin.get("white", LabelStyle.class))).align(alignment).pad(5);
        entityRoot.row();
        Table bars = new Table(uiSkin);
        ProgressBar hpBar = new ProgressBar(0, entity.getMaxHp(), 1, false, uiSkin);
        hpBar.setStyle(uiSkin.get("hp-bar", ProgressBarStyle.class));
        hpBar.setValue(entity.getHp());
        hpBar.setColor(Color.RED);
        hpBars.put(entity, hpBar);
        bars.row();
        bars.add(new Label("HP:", uiSkin.get("white", LabelStyle.class))).align(alignment).pad(5);
        bars.add(hpBar).pad(5).expand().fill();
        if (entity instanceof Player) {
            ProgressBar mpBar = new ProgressBar(0, player.getMaxMp(), 1, false, uiSkin);
            this.mpBar= mpBar;
            bars.row();
            mpBar.setStyle(uiSkin.get("mp-bar", ProgressBarStyle.class));
            mpBar.setValue(player.getMp());
            mpBar.setColor(Color.BLUE);
            bars.add(new Label("MP:", uiSkin.get("white", LabelStyle.class))).align(alignment).pad(5);
            bars.add(mpBar).pad(5).expand().fill();
        }
        entityRoot.add(bars).expandX().fillX();
        return entityRoot;
    }

    public enum CombatState {
        IN_COMBAT,
        SELECTING_REWARDS,
        SELECTING_NEXT_ROOM
    }

    public Table buildCombatUI() {
        Table screenRoot = new Table(uiSkin);
        Table playerHUD = new Table(uiSkin);
        playerHUD.setBackground("buttonUp");
        playerHUD.row();
        playerHUD.add(buildEntityDisplay(player, Align.left)).expandX().fillX().pad(5);
        Table combatHUD = new Table(uiSkin);
        combatHUD.setBackground("overlayBg");
        combatHUD.row();
        combatHUD.add(new ScrollPane(combatLog, uiSkin)).expand().fill();
        combatHUD.row();
        combatHUD.add(playerChoices).expandX().fillX().minHeight(300);
        Table enemyHUD = new Table(uiSkin);
        enemyHUD.setBackground("buttonUp");
        for (Enemy e : combatData.getEnemies()) {
            enemyHUD.row();
            enemyHUD.add(buildEntityDisplay(e, Align.right)).expandX().fillX().pad(5);
        }
        screenRoot.add(playerHUD).expandY().fillY().minWidth(350);
        screenRoot.add(combatHUD).expand().fill();
        screenRoot.add(enemyHUD).expandY().fillY().minWidth(350);
        return screenRoot;
    }

    @Override
    public Table buildCurrentRoomUI() {
        switch (state) {
            case IN_COMBAT:
                return buildCombatUI();
            case SELECTING_NEXT_ROOM:
                return buildRoomSelectUI();
            default:
                throw new RuntimeException("not implemented");
        }
    }

    @Override
    public void render(float delta) {
        for (Entry<Entity, ProgressBar> e : hpBars.entrySet()) {
            ProgressBar bar = e.getValue();
            Entity entity = e.getKey();
            bar.setValue(entity.getHp());
        }
        mpBar.setValue(player.getMp());
        if (!viewingOverlay && state == CombatState.IN_COMBAT && combatStarted) {
            timeUntilNextAction = MathUtils.clamp(timeUntilNextAction + delta, 0f, 0.5f);
            if (timeUntilNextAction >= 0.5 && !waitingForPlayerChoice) {
                boolean shouldPlayerAct = instance.processNextAction(combatLog, game.getDb());
                if (!shouldPlayerAct) {
                    timeUntilNextAction = 0;
                } else {
                    waitingForPlayerChoice = true;
                    showPlayerChoices();
                }
            }
            if (waitingForPlayerChoice && playerChoice != null) {
                instance.processPlayerAction(combatLog, game.getDb(), playerChoice);
                timeUntilNextAction = 0;
                waitingForPlayerChoice = false;
                playerChoice = null;
                waitForEnemies();
            }
        }
        super.render(delta);
    }
}
