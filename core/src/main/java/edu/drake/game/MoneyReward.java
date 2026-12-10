package edu.drake.game;

import java.io.Serializable;

import edu.drake.Main;
import edu.drake.Player;

public class MoneyReward implements CombatReward, Serializable {
    private int dollars;

    public MoneyReward(int money) {
        dollars = money;
    }
    @Override
    public void collect(Player player, Main game) {
        player.increaseMoney(dollars);
    }

    public int getDollars() {
        return dollars;
    }

    @Override
    public String toString() {
        return "$" + dollars;
    }
}
