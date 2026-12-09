package edu.drake.screens.rooms;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import edu.drake.Main;
import edu.drake.game.ShopData;

public class ShopRoom extends Room {
    private ShopData shopData;
    public ShopRoom(Main game, boolean noIncrement) {
        super(game, noIncrement);
        shopData = (ShopData) game.getRun().getCurrent();
        if (shopData == null) {
            throw new IllegalStateException();
        }
    }

    @Override
    public Table buildCurrentRoomUI() {
        Table screenRoot = new Table(uiSkin);
        screenRoot.row();
        screenRoot.add(new Label("SHOP", uiSkin)).fill().center();
        ScrollPane pane = new ScrollPane(screenRoot, uiSkin);
        screenRoot.add(pane);
        return screenRoot;
    }
}
