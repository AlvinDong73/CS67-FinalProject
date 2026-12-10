package edu.drake.game;

import edu.drake.Main;
import edu.drake.Player;

public interface CombatReward {
    public void collect(Player player, Main game);
}
