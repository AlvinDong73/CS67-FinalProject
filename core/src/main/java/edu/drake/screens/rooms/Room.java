package edu.drake.screens.rooms;

import java.util.Map.Entry;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Player;
import edu.drake.RunState;
import edu.drake.Skill;
import edu.drake.game.RoomType;
import edu.drake.screens.KeyboardInput;
import edu.drake.screens.MainMenu;
import edu.drake.screens.UIScreen;

public abstract class Room extends UIScreen {
    protected InputProcessor keyboard;
    protected Player player;
    protected Table mainTable;
    private Label moneyLabel;

    public Room(Main game, boolean noIncrement) {
        game.save();
        Player p = game.getRun().getPlayer();
        this.player = game.getRun().getPlayer();
        if (!noIncrement) {
            if (p.getRoom() >= p.getRoomsPerLevel(game)) {
                p.nextLevel();
                game.getRun().setSeenRandomShop(false);
            } else {
                p.incrementRoom();
            }
        }
        moneyLabel = null;
        super(game);
    }

    @Override
    public InputProcessor getInput() {
        this.keyboard = new KeyboardInput() {
            @Override
            public boolean keyDown(int keycode) {
                switch (keycode) {
                    case Input.Keys.ESCAPE:
                        togglePause();
                        return true;
                    default:
                        return false;
                }
            }
            @Override
            public boolean keyTyped(char character) {
                return false;
            }
            @Override
            public boolean keyUp(int keycode) {
                return false;
            }
        };
        return new InputMultiplexer(super.getInput(), keyboard);
    }

    public void togglePause() {
        if (viewingOverlay) {
            hideOverlay();
        } else {
            showOverlay(buildPauseMenuUI());
        }
    }

    public Table buildRoomSelectUI() {
        Table screenRoot = new Table(uiSkin);
        Label label = new Label("Select a Room", uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(label).expand().pad(10).center();

        RunState state = game.getRun();

        TextButton left = new TextButton(state.getLeft().toString(), uiSkin);
        left.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                state.setCurrent(state.getLeft());
                state.setRooms(game);
                if (state.getCurrent().getType() != RoomType.SHOP) {
                    game.setScreen(new CombatRoom(game, false));
                } else {
                    game.setScreen(new ShopRoom(game, false));
                }
            }
        });

        Table buttonRow = new Table(uiSkin);
        buttonRow.row();
        buttonRow.add(left)
            .pad(10)
            .minWidth(300)
            .minHeight(200)
            .center();
        if (state.getRight() != null) {
            TextButton right = new TextButton(state.getRight().toString(), uiSkin);
            right.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.getRun().setCurrent(state.getRight());
                    state.setRooms(game);
                    if (state.getCurrent().getType() != RoomType.SHOP) {
                        game.setScreen(new CombatRoom(game, false));
                    } else {
                        game.setScreen(new ShopRoom(game, false));
                    }
                }
            });
            buttonRow.add(right)
                .pad(10)
                .minWidth(300)
                .minHeight(200)
                .center();
        }
        screenRoot.row();
        screenRoot.add(buttonRow).expand().center();
        return screenRoot;
    }

    public Table buildPlayerDetailsUI() {
        Table screenRoot = new Table(uiSkin);
        Label label = new Label("Player Details", uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(label).pad(10).center().colspan(2);
        Label playerDesc = new Label(player.toString(), uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(playerDesc).pad(10).center();
        screenRoot.setBackground("overlayBg");
        Table items = new Table(uiSkin);
        for (Entry<String, Integer> e : player.getInventoryHashMap().entrySet()) {
            items.row();
            Item curr = new Item(e.getKey());
            items.add(new Label(e.getKey(), uiSkin.get("white", LabelStyle.class))).left().expand().pad(5);
            items.add(new Label(e.getValue()+"/"+curr.getCapacity(), uiSkin.get("white", LabelStyle.class))).right().pad(5);
        }
        if (player.getInventoryHashMap().isEmpty()) {
            items.row();
            items.add(new Label("NO ITEMS", uiSkin.get("white", LabelStyle.class))).center().expand().pad(5);
        }
        screenRoot.add(new ScrollPane(items, uiSkin)).minSize(200, 350);
        Table allSkills = new Table(uiSkin);
        for (String e : player.getSkills()) {
            allSkills.row();
            Skill curr = game.getDb().getSkill(e);
            allSkills.add(new Label(e, uiSkin.get("white", LabelStyle.class))).left().expand().pad(5);
            String cost = String.valueOf(curr.getCost());
            if (curr.getType().equals("strength")) {
                cost += " HP";
            } else if (curr.getType().equals(e)) {
                cost = "N/A";
            } else {
                cost += " MP";
            }
            allSkills.add(new Label(cost, uiSkin.get("white", LabelStyle.class))).right().pad(5);
        }
        if (player.getSkills().isEmpty()) {
            allSkills.row();
            allSkills.add(new Label("NO SKILLS", uiSkin.get("white", LabelStyle.class))).center().expand().pad(5);
        }
        screenRoot.add(new ScrollPane(allSkills, uiSkin)).minSize(200, 350);
        screenRoot.row();
        TextButton resume = new TextButton("Resume", uiSkin);
        resume.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                togglePause();
            }
        });
        screenRoot.add(resume)
            .pad(10)
            .minWidth(300)
            .colspan(2);
        return screenRoot;
    }

    public Table buildPauseMenuUI() {
        Table screenRoot = new Table(uiSkin);
        Label label = new Label("Paused", uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(label).pad(30).center();

        TextButton mainMenu = new TextButton("Main Menu", uiSkin);
        mainMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.save();
                game.setScreen(new MainMenu(game));
            }
        });
        TextButton quit = new TextButton("Forefit Run", uiSkin);
        quit.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.clear();
                game.setScreen(new MainMenu(game));
            }
        });
        TextButton resume = new TextButton("Resume", uiSkin);
        resume.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                togglePause();
            }
        });

        screenRoot.row();
        screenRoot.add(mainMenu)
            .pad(10)
            .minWidth(300);
        screenRoot.row();
        screenRoot.add(quit)
            .pad(10)
            .minWidth(300);
        screenRoot.row();
        screenRoot.add(resume)
            .pad(10)
            .minWidth(300);

        screenRoot.setBackground("overlayBg");

        return screenRoot;
    }

    public Table buildGameOver() {
        Table screenRoot = new Table(uiSkin);
        TextButton quit = new TextButton("Return To Main Menu", uiSkin);
        quit.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.clear();
                game.setScreen(new MainMenu(game));
            }
        });
        screenRoot.row();
        screenRoot.add(new Label("GAME OVER", uiSkin.get("white", LabelStyle.class)))
            .pad(10);
        screenRoot.row();
        screenRoot.add(quit)
            .pad(10)
            .minWidth(300);
        return screenRoot;
    }

    public abstract Table buildCurrentRoomUI();

    public Table buildHUD() {
        Table hud = new Table(uiSkin);
        hud.setBackground("base");
        Label name = new Label(player.getName(), uiSkin);
        Label progress1 = new Label("Room " + player.getRoom() + "/" + player.getRoomsPerLevel(game), uiSkin);
        Label progress2 = new Label("Sector " + player.getLevel() + "/5 (" + player.getLevelName(game) + ")", uiSkin);
        TextButton viewStats = new TextButton("Stats", uiSkin);
        viewStats.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showOverlay(buildPlayerDetailsUI());
            }
        });
        TextButton pauseMenu = new TextButton("Pause", uiSkin);
        pauseMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showOverlay(buildPauseMenuUI());
            }
        });
        hud.row();
        hud.add(name).pad(5).padRight(30).left();
        hud.add(progress1).pad(5).left();
        hud.add(progress2).pad(5).padRight(30).left();
        hud.add(moneyLabel).pad(5).left().expand();
        hud.add(viewStats).pad(5).minWidth(100);
        hud.add(pauseMenu).pad(5).minWidth(100);
        return hud;
    }

    public void refreshUI() {
        mainTable.clear();
        mainTable.row();
        mainTable.add(buildHUD()).expandX().fillX();
        mainTable.row();
        mainTable.add(buildCurrentRoomUI()).expand().fill();
    }

    @Override
    public void initUI(Table root) {
        mainTable = new Table(uiSkin);
        moneyLabel = new Label(String.valueOf("$"+player.getMoney()), uiSkin);
        uiRoot.setBackground(uiSkin.getDrawable("f"+player.getLevel()));
        uiRoot.add(mainTable).expand().fill().center();
        refreshUI();
    }

    @Override
    public void render(float delta) {
        moneyLabel.setText("$"+String.valueOf(player.getMoney()));
        super.render(delta);
    }
}