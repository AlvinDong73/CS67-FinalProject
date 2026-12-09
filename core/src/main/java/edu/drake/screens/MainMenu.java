package edu.drake.screens;

import java.util.Optional;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;

import edu.drake.Main;
import edu.drake.RunState;
import edu.drake.game.RoomType;
import edu.drake.screens.rooms.CombatRoom;

public class MainMenu extends UIScreen {

    public MainMenu(Main game) {
        super(game);
    }

    @Override
    public void initUI(Table root) {
        root.row();
        root.add(new Label("Hello World", uiSkin.get("white", LabelStyle.class)))
            .expand()
            .center();
        root.row();
        Table menu = new Table();
        TextButton play = new TextButton("Start New Run", uiSkin);
        play.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // TODO: Transition into new run
                RunState state = new RunState(game.getPreferences().getString("name", "The Nameless"), game);
                game.setRun(state);
                game.setScreen(new CombatRoom(game, false));
            }
        });
        TextButton continueRun = new TextButton("Continue Run", uiSkin);
        continueRun.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.load();
                if (game.getRun().getCurrent().getType() != RoomType.SHOP) {
                    game.setScreen(new CombatRoom(game, true));
                } else {
                    // TODO: Shop screen
                }
            }
        });
        continueRun.setDisabled(!game.hasSavedRun());
        TextButton settings = new TextButton("Settings", uiSkin);
        settings.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showOverlay(buildSettingsUI());
            }
        });
        TextButton quit = new TextButton("Quit Game", uiSkin);
        quit.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        menu.row();
        menu.add(play)
            .pad(10)
            .minWidth(300);
        menu.row();
        menu.add(continueRun)
            .pad(10)
            .minWidth(300);
        menu.row();
        menu.add(settings)
            .pad(10)
            .minWidth(300);
        menu.row();
        menu.add(quit)
            .pad(10)
            .minWidth(300);
        root.add(menu)
            .expand()
            .center();

        Sprite s = game.getManager().get("sprites/art.atlas", TextureAtlas.class).createSprite("bizarreadventuretitle");
        s.setColor(new Color(0.8f, 0.8f, 0.8f, 1));
        root.setBackground(new SpriteDrawable(s));
    }

    public Table buildSettingsUI() {
        Table screenRoot = new Table(uiSkin);
        String oldName = game.getPreferences().getString("name", "The Nameless");
        Label label = new Label("Settings", uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(label).pad(30).center();

        Label nameDesc = new Label("Character Name", uiSkin.get("white", LabelStyle.class));
        TextField name = new TextField(game.getPreferences().getString("name", "The Nameless"), uiSkin);
        Label nameDesc2 = new Label("(Takes effect on new run)", uiSkin.get("white", LabelStyle.class));

        TextButton ret = new TextButton("Return", uiSkin);
        ret.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hideOverlay();
                game.getPreferences().flush();
            }
        });
        
        name.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String newName = Optional.ofNullable(name.getText()).orElse("The Nameless");
                game.getPreferences().putString("name", newName);

                if (newName.equals(oldName)) {
                    ret.setText("Return");
                } else {
                    ret.setText("Save and Return");
                }
            }
        });

        screenRoot.row();
        screenRoot.add(nameDesc)
            .pad(10)
            .center();
        screenRoot.row();
        screenRoot.add(name)
            .pad(10)
            .minWidth(300);
        screenRoot.row();
        screenRoot.add(nameDesc2)
            .pad(10)
            .center();
        screenRoot.row();
        screenRoot.add(ret)
            .pad(10)
            .minWidth(300);

        screenRoot.setBackground("overlayBg");

        return screenRoot;
    }
}
