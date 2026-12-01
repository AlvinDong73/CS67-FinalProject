package edu.drake.game;

import edu.drake.Main;

public class BossData extends CombatData {
    public BossData() {
        super();
        type = RoomType.BOSS;
        rewardType = ExtraRewardType.BOSS_REWARD;
    }

    @Override
    public String toString() {
        return type.toString() + "\n\nBeat this boss to\nprogress to the\nnext level";
    }

    @Override
    public void populateEnemies(int floor, Main game) {
        enemies = game.getSectors().get(floor - 1).getBossEncounter();
    }
}
