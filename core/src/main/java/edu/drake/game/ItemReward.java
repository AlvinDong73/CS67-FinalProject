package edu.drake.game;

import java.io.Serializable;

import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Player;

public class ItemReward implements Serializable, CombatReward {
    private Item item;
    @Override
    public void collect(Player player, Main game) {
        player.addItem(item.getName());
    }
    public ItemReward(Item i) {
        item = i;
    }
    public Item getItem() {
        return item;
    }

    @Override
    public String toString() {
        return item.getName() + " (x1)";
    }
}
