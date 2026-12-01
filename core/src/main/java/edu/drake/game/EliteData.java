package edu.drake.game;

import edu.drake.Main;

public class EliteData extends CombatData {
    public EliteData() {
        super();
        type = RoomType.ELITE;
    }

    public EliteData(ExtraRewardType rewardType) {
        super(rewardType);
        type = RoomType.ELITE;
    }

    @Override
    public String toString() {
        return super.toString() + "\nRewards are better";
    }

    @Override
    public void populateEnemies(int floor, Main game) {
        game.getSectors().get(floor - 1).getEliteEncounter();
    }
}
