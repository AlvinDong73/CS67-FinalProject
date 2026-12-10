package edu.drake.game;

import edu.drake.Player;
import edu.drake.Shop;
import edu.drake.SkillDatabase;

public class ShopData extends RoomData {
    private Shop shop;
    private boolean initialized;

    public ShopData() {
        super();
        type = RoomType.SHOP;
        shop = new Shop();
        initialized = false;
    }

    @Override
    public String toString() {
        return type.toString() + "\n\nSpend your money on new \n skills, items, and stats";
    }

    public Shop getShop() {
        return shop;
    }

    public void init(Player p, SkillDatabase d) {
        shop.updateShop(p, d);
        initialized = true;
    }

    public boolean isInitialized() {
        return initialized;
    }
}
