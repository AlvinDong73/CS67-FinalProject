package edu.drake.game;

import java.io.Serializable;

import com.badlogic.gdx.Game;

import edu.drake.Player;

public class MoneyReward implements CombatReward, Serializable {
    private int dollars;

    public MoneyReward(int money) {
        dollars = money;
    }
    @Override
    public void collect(Player player, Game game) {
        player.increaseMoney(dollars);
    }
}
