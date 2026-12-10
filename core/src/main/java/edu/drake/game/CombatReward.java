package edu.drake.game;

import com.badlogic.gdx.Game;

import edu.drake.Player;

public interface CombatReward {
    public void collect(Player player, Game game);
}
