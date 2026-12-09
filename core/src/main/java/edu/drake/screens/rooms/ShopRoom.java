package edu.drake.screens.rooms;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import edu.drake.Main;
import edu.drake.game.ShopData;

public class ShopRoom extends Room {
    private ShopData shopData;
    private ShopState state = ShopState.IN_SHOP;

    public ShopRoom(Main game, boolean noIncrement) {
        super(game, noIncrement);
        shopData = (ShopData) game.getRun().getCurrent();
        if (shopData == null) {
            throw new IllegalStateException();
        }
        shopData.init(game.getRun().getPlayer(), game.getDb());
    }

    public enum ShopState {
        IN_SHOP,
        SELECTING_NEXT_ROOM
    }

    public Table buildShopUI() {
        Table screenRoot = new Table(uiSkin);
        Label label = new Label("Shop", uiSkin);
        screenRoot.row();
        screenRoot.add(label).expand().pad(10).center();

        return screenRoot;
    }

    @Override
    public Table buildCurrentRoomUI() {
        switch (state) {
            case IN_SHOP:
                return buildShopUI();
            case SELECTING_NEXT_ROOM:
                return buildRoomSelectUI();
            default:
                throw new RuntimeException("not implemented");
        }
    }
}
