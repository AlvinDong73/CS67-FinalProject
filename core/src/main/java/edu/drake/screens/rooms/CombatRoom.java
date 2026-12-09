package edu.drake.screens.rooms;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import edu.drake.Main;
import edu.drake.game.CombatData;

public class CombatRoom extends Room {
    private CombatData combatData;
    private CombatState state = CombatState.IN_COMBAT;

    public CombatRoom(Main game, boolean noIncrement) {
        super(game, noIncrement);
        combatData = (CombatData) game.getRun().getCurrent();
        if (combatData == null) {
            throw new IllegalStateException();
        }
        combatData.populateEnemies(player.getLevel(), game);
    }

    public enum CombatState {
        IN_COMBAT,
        SELECTING_REWARDS,
        SELECTING_NEXT_ROOM
    }

    public Table buildCombatUI() {
        Table screenRoot = new Table(uiSkin);
        Label label = new Label("COMBAT PLACEHOLDER", uiSkin.get("white", LabelStyle.class));
        screenRoot.row();
        screenRoot.add(label).expand().pad(10).center();

        TextButton lose = new TextButton("Lose Combat", uiSkin);
        lose.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                
            }
        });
        TextButton win = new TextButton("Win Combat", uiSkin);
        win.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
            }
        });
        screenRoot.row();
        screenRoot.add(lose)
            .pad(10)
            .minWidth(300);
        screenRoot.row();
        screenRoot.add(win)
            .pad(10)
            .minWidth(300);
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
}
