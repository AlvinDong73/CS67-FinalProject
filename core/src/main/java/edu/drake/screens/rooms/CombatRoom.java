package edu.drake.screens.rooms;

import java.util.ArrayList;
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
import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Player;
import edu.drake.Skill;
import edu.drake.game.CombatData;
import edu.drake.game.CombatInstance;
import edu.drake.game.CombatReward;
import edu.drake.game.ItemReward;
import edu.drake.game.MoneyReward;
import edu.drake.game.SkillReward;
import edu.drake.game.StatReward;
import edu.drake.game.StatReward.PossibleStatBuff;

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
    private ArrayList<String> contextStack;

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
            state = CombatState.SELECTING_NEXT_ROOM;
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
        contextStack = new ArrayList<>();
    }

    public void submitContextStack() {
        String res = "";
        for (int i = 0; i < contextStack.size(); i++) {
            res += contextStack.get(i);
            if (i < contextStack.size() - 1) {
                res += " ";
            }
        }
        contextStack.clear();
        playerChoice = res;
    }

    public void waitForEnemies() {
        playerChoices.clearChildren();
        playerChoices.row();
        playerChoices.add(new Label("Waiting for Enemy Actions", uiSkin.get("white", LabelStyle.class))).center();
    }

    public void showItemChoices() {
        playerChoices.clearChildren();
        playerChoices.row();
        Table all = new Table(uiSkin);
        for (Entry<String, Integer> entry : player.getInventoryHashMap().entrySet()) {
            String itemName = entry.getKey();
            Item item = new Item(itemName);
            all.row();
            all.add(new Label(itemName + " x" + entry.getValue(), uiSkin.get("white", LabelStyle.class)))
                .left()
                .expandX();
            TextButton use = new TextButton("Use", uiSkin);
            use.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    contextStack.add(itemName);
                    if (item.getType().equals("attack")
                            && game.getDb().getSkill(item.getSkillName()).getTarget().equals("single-target")) {
                        showTargetChoices();
                    } else {
                        submitContextStack();
                    }
                }
            });
            all.add(use).minSize(100, 60);
        }
        playerChoices.add(new ScrollPane(all)).size(600, 300);
        TextButton back = new TextButton("Back", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                contextStack.removeLast();
                showPlayerChoices();
            }
        });
        playerChoices.add(back).minSize(300, 80).pad(5).center();
    }

    public void showSkillChoices() {
        playerChoices.clearChildren();
        playerChoices.row();
        Table all = new Table(uiSkin);
        for (String active : player.getActiveSkills()) {
            if (active.equals("Attack")) {
                continue;
            }
            all.row();
            all.add(new Label(active, uiSkin.get("white", LabelStyle.class)))
                .left()
                .expandX();
            TextButton use = new TextButton("Use", uiSkin);
            use.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    contextStack.add(active);
                    if (game.getDb().getSkill(active).getTarget().equals("single-target")) {
                        showTargetChoices();
                    } else {
                        submitContextStack();
                    }
                }
            });
            Skill s = game.getDb().getSkill(active);
            if (s.getType().equals("strength") && s.getCost() > player.getHp()) {
                use.setDisabled(true);
            } else if (s.getCost() > player.getMp()) {
                use.setDisabled(true);
            }
            all.add(use).minSize(100, 60);
        }
        playerChoices.add(new ScrollPane(all)).size(600, 300);
        TextButton back = new TextButton("Back", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                contextStack.removeLast();
                showPlayerChoices();
            }
        });
        playerChoices.add(back).minSize(300, 80).pad(5).center();
    }

    public void showTargetChoices() {
        playerChoices.clearChildren();
        playerChoices.row();
        Table choices = new Table(uiSkin);
        for (int i = 0; i < instance.getAllCombatants().size(); i++) {
            Entity e = instance.getAllCombatants().get(i);
            if (e.getType().equals("enemy")) {
                choices.row();
                choices.add(new Label(e.getName() + " (" + e.getHp() +"/"+ e.getMaxHp() + ")", uiSkin.get("white", LabelStyle.class)))
                    .left()
                    .expandX();
                TextButton b = new TextButton("Target", uiSkin);
                int n = i;
                b.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        contextStack.add(String.valueOf(n));
                        submitContextStack();
                    }
                });
                choices.add(b).minSize(100, 60);
            }
        }
        playerChoices.add(new ScrollPane(choices)).size(600, 300);
        TextButton back = new TextButton("Back", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String removed = contextStack.removeLast();
                if (removed.equals("attack")) {
                    showPlayerChoices();
                    return;
                }
                String ogContext = contextStack.getFirst();
                if (ogContext.equals("item")) {
                    showItemChoices();
                } else if (ogContext.equals("skill")) {
                    showSkillChoices();
                } 
            }
        });
        playerChoices.add(back).minSize(300, 80).pad(5).center();
    }

    public void showPlayerChoices() {
        playerChoices.clearChildren();
        playerChoices.row();
        TextButton sk = new TextButton("Skill", uiSkin);
        sk.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                contextStack.add("skill");
                showSkillChoices();
            }
        });
        TextButton atk = new TextButton("Attack", uiSkin);
        atk.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                contextStack.add("attack");
                showTargetChoices();
            }
        });
        TextButton it = new TextButton("Item", uiSkin);
        it.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                contextStack.add("item");
                showItemChoices();
            }
        });
        if (player.getInventoryHashMap().isEmpty()) {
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
        SELECTING_NEXT_ROOM,
        GAME_OVER,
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
            case GAME_OVER:
                return buildGameOver();
            case SELECTING_REWARDS:
                return buildRewards();
            default:
                throw new RuntimeException("not implemented");
        }
    }

    public Table buildRewards() {
        Table root = new Table(uiSkin);
        Label rewards = new Label("Rewards!", uiSkin.get("white", LabelStyle.class));
        root.row();
        root.add(rewards).pad(10);
        Table rewardsTable = new Table(uiSkin);
        if (combatData.getRewards().isEmpty()) {
            combatData.populateRewards(player.getLevel(), game);
        }
        for (int i = 0; i < combatData.getRewards().size(); i++) {
            CombatReward r = combatData.getRewards().get(i);
            if (r instanceof MoneyReward || r instanceof ItemReward) {
                int copy = i;
                TextButton claim = new TextButton(r.toString(), uiSkin);
                claim.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        r.collect(player, game);
                        combatData.getRewards().remove(copy);
                        refreshUI();
                    }
                });
                rewardsTable.row();
                rewardsTable.add(claim).size(300, 100).pad(10).center();
            } else if (r instanceof StatReward) {
                TextButton claim = new TextButton(r.toString(), uiSkin);
                int copy = i;
                claim.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        showStatSelect((StatReward) r, copy);
                    }
                });
                rewardsTable.row();
                rewardsTable.add(claim).size(300, 100).pad(10).center();
            } else {
                TextButton claim = new TextButton(r.toString(), uiSkin);
                int copy = i;
                claim.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        showSkillSelect((SkillReward) r, copy);
                    }
                });
                rewardsTable.row();
                rewardsTable.add(claim).size(300, 100).pad(10).center();
            }
        }
        root.row();
        root.add(new ScrollPane(rewardsTable, uiSkin)).minSize(400, 600);
        TextButton back = new TextButton("Select Next Room", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                state = CombatState.SELECTING_NEXT_ROOM;
                refreshUI();
            }
        });
        root.row();
        root.add(back).minSize(300, 100).pad(10);
        return root;
    }

    public void showStatSelect(StatReward s, int index) {
        Table popup = new Table(uiSkin);
        popup.row();
        for (int i = 0; i < s.getChoices().size(); i++) {
            PossibleStatBuff buff = s.getChoices().get(i);
            TextButton b = new TextButton(s.getStatDesc(buff), uiSkin);
            int copy = i;
            b.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    s.setSelection(copy);
                    s.collect(player, game);
                    combatData.getRewards().remove(index);
                    refreshUI();
                    hideOverlay();
                }
            });
            popup.add(b).size(250, 150).pad(10);
        }
        popup.row();
        TextButton back = new TextButton("Back", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hideOverlay();
            }
        });
        popup.add(back).colspan(3).pad(10)
            .minWidth(300);
        popup.setBackground("overlayBg");
        showOverlay(popup);
    }

    public void showSkillSelect(SkillReward s, int index) {
        Table popup = new Table(uiSkin);
        popup.row();
        for (int i = 0; i < s.getSkillChoices().length; i++) {
            String skill = s.getSkillChoices()[i];
            TextButton b = new TextButton(skill, uiSkin);
            int copy = i;
            b.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    s.setSelection(copy);
                    s.collect(player, game);
                    combatData.getRewards().remove(index);
                    refreshUI();
                    hideOverlay();
                }
            });
            popup.add(b).size(250, 150).pad(10);
        }
        popup.row();
        TextButton back = new TextButton("Back", uiSkin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hideOverlay();
            }
        });
        popup.add(back).colspan(s.getSkillChoices().length).pad(10)
            .minWidth(300);
        popup.setBackground("overlayBg");
        showOverlay(popup);
    }

    @Override
    public void render(float delta) {
        for (Entry<Entity, ProgressBar> e : hpBars.entrySet()) {
            ProgressBar bar = e.getValue();
            Entity entity = e.getKey();
            bar.setValue(entity.getHp());
        }
        if (!instance.isCombatWon().isEmpty() && state == CombatState.IN_COMBAT) {
            if (instance.isCombatWon().get()) {
                state = CombatState.SELECTING_REWARDS;
                refreshUI();
            } else {
                state = CombatState.GAME_OVER;
                refreshUI();
            }
        }
        mpBar.setValue(player.getMp());
        if (!viewingOverlay && state == CombatState.IN_COMBAT && combatStarted) {
            timeUntilNextAction = MathUtils.clamp(timeUntilNextAction + delta, 0f, 0.5f);
            if (timeUntilNextAction >= 0.5 && !waitingForPlayerChoice) {
                boolean shouldPlayerAct = instance.processNextAction(combatLog, game.getDb());
                if (!shouldPlayerAct) {
                    timeUntilNextAction = 0;
                    instance.cullDeadEntities();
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
                instance.cullDeadEntities();
                waitForEnemies();
            }
        }
        super.render(delta);
    }
}
