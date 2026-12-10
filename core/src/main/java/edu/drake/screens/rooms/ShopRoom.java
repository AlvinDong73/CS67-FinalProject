package edu.drake.screens.rooms;

import java.util.ArrayList;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;

import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Shop;
import edu.drake.Shop.PurchaseResult;
import edu.drake.Skill;
import edu.drake.SkillDatabase;
import edu.drake.game.ShopData;

public class ShopRoom extends Room {
    private ShopData shopData;
    private ShopState state = ShopState.IN_SHOP;
    private ArrayList<Button> buyButtons;

    // Persistent across rebuilds so buying doesn't reset the scroll position
    private Table itemList;
    private Label statusLabel;
    private TextButton refreshButton;

    public ShopRoom(Main game, boolean noIncrement) {
        super(game, noIncrement);
        shopData = (ShopData) game.getRun().getCurrent();
        if (shopData == null) {
            throw new IllegalStateException();
        }
        if (!shopData.isInitialized()) {
            shopData.init(game.getRun().getPlayer(), game.getDb());
        }
        buyButtons = new ArrayList<>();
    }

    public enum ShopState {
        IN_SHOP,
        SELECTING_NEXT_ROOM
    }

    private Shop shop() {
        return shopData.getShop();
    }

    private SkillDatabase db() {
        return game.getDb();
    }

    private static String prettyName(String name) {
        return name.replace('_', ' ');
    }

    public Table buildShopUI() {
        Table screenRoot = new Table(uiSkin);
        LabelStyle white = uiSkin.get("white", LabelStyle.class);

        Label label = new Label("Shop", white);
        screenRoot.row();
        screenRoot.add(label).pad(10).center();

        // Panel containing the scrollable stock list
        Table panel = new Table(uiSkin);
        panel.setBackground("overlayBg");

        itemList = new Table(uiSkin);
        itemList.top();
        populateItemList();

        ScrollPane pane = new ScrollPane(itemList, uiSkin);
        pane.setFadeScrollBars(false);
        pane.setScrollingDisabled(true, false);
        panel.row();
        panel.add(pane).expand().fill().pad(10);

        statusLabel = new Label("", white);
        statusLabel.setAlignment(Align.center);
        panel.row();
        panel.add(statusLabel).expandX().fillX().pad(5);

        screenRoot.row();
        screenRoot.add(panel).expand().fill().pad(10, 40, 10, 40);

        // Bottom row: refresh + proceed
        refreshButton = new TextButton("", uiSkin);
        updateRefreshButton();
        refreshButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int cost = shop().getRefreshCost();
                if (shop().refresh(player, db())) {
                    statusLabel.setText(cost == 0 ? "Stock refreshed." : "Stock refreshed for $" + cost + ".");
                    populateItemList();
                } else {
                    statusLabel.setText("You can't afford to refresh.");
                }
                updateRefreshButton();
            }
        });

        TextButton next = new TextButton("Proceed", uiSkin);
        next.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                state = ShopState.SELECTING_NEXT_ROOM;
                refreshUI();
            }
        });

        Table buttonRow = new Table(uiSkin);
        buttonRow.add(refreshButton).minSize(300, 75).pad(5);
        buttonRow.add(next).minSize(400, 75).pad(5);
        screenRoot.row();
        screenRoot.add(buttonRow).pad(5);
        return screenRoot;
    }

    /** (Re)builds the rows inside the scroll pane from the shop's current slots. */
    private void populateItemList() {
        itemList.clear();
        buyButtons.clear();
        LabelStyle white = uiSkin.get("white", LabelStyle.class);

        // Header
        itemList.row();
        itemList.add(new Label("Name", white)).left().pad(5).expandX();
        itemList.add(new Label("Type", white)).left().pad(5);
        itemList.add(new Label("Owned", white)).center().pad(5);
        itemList.add(new Label("Price", white)).right().pad(5);
        itemList.add().pad(5);

        boolean addedSkillHeader = false;
        for (int i = 0; i < shop().getSlotCount(); i++) {
            if (shop().isSkillSlot(i) && !addedSkillHeader) {
                itemList.row();
                itemList.add(new Label("Skills", white)).left().colspan(5).padTop(15).padLeft(5);
                addedSkillHeader = true;
            }
            addSlotRow(i, white);
        }
    }

    private void addSlotRow(int index, LabelStyle style) {
        String name = shop().getSlot(index);
        itemList.row();

        if (name == null) {
            itemList.add(new Label("(sold out)", style)).left().pad(5).colspan(5);
            return;
        }

        String type;
        String owned;
        String description;
        if (shop().isSkillSlot(index)) {
            Skill skill = db().getSkill(name);
            type = "Skill (Lv " + skill.getLevel() + ")";
            owned = "-";
            description = skill.getEffect().trim();
        } else {
            Item item = new Item(name);
            type = item.getType();
            owned = player.checkForItem(name) + "/" + item.getCapacity();
            description = item.getEffect().trim();
        }

        Table nameCell = new Table(uiSkin);
        nameCell.add(new Label(prettyName(name), style)).center();
        if (!description.isEmpty()) {
            nameCell.row();
            Label desc = new Label(prettyName(description), uiSkin);
            desc.setFontScale(0.8f);
            nameCell.add(desc).left();
        }

        itemList.add(nameCell).center().pad(5).expandX().fillX();
        itemList.add(new Label(type, style)).left().pad(5);
        itemList.add(new Label(owned, style)).center().pad(5);
        itemList.add(new Label("$" + shop().getCost(index, db()), style)).right().pad(5);

        TextButton buy = new TextButton("Buy", uiSkin);
        PurchaseResult check = shop().canBuy(index, player, db());
        buy.setDisabled(check != PurchaseResult.SUCCESS);
        if (check == PurchaseResult.AT_CAPACITY) {
            buy.setText("Full");
        }
        buy.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (buy.isDisabled()) {
                    return;
                }
                PurchaseResult result = shop().buy(index, player, db());
                statusLabel.setText(messageFor(result, prettyName(name)));
                populateItemList();
                updateRefreshButton();
            }
        });
        buyButtons.add(buy);
        itemList.add(buy).minWidth(120).pad(5);
    }

    private String messageFor(PurchaseResult result, String name) {
        switch (result) {
            case SUCCESS:
                return "Bought " + name + ".";
            case INSUFFICIENT_FUNDS:
                return "You don't have enough money for " + name + ".";
            case AT_CAPACITY:
                return "You can't carry any more " + name + ".";
            case UNAVAILABLE:
            default:
                return "That's no longer available.";
        }
    }

    private void updateRefreshButton() {
        int cost = shop().getRefreshCost();
        refreshButton.setText(cost == 0 ? "Refresh (Free)" : "Refresh ($" + cost + ")");
        refreshButton.setDisabled(cost > player.getMoney());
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
