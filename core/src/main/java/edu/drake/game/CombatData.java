package edu.drake.game;

import java.util.ArrayList;

import edu.drake.Enemy;
import edu.drake.Main;

public class CombatData extends RoomData {
    protected ExtraRewardType rewardType;
    protected boolean completed;
    protected boolean initialized;
    protected ArrayList<Enemy> enemies;
    protected ArrayList<CombatReward> rewards;

    public CombatData() {
        type = RoomType.COMBAT;
        completed = false;
        initialized = false;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public CombatData(ExtraRewardType rewardType) {
        type = RoomType.COMBAT;
        completed = false;
        this.rewardType = rewardType;
        initialized = false;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void populateEnemies(int floor, Main game) {
        enemies = game.getSectors().get(floor - 1).getNormalEncounter(floor);
        initialized = true;
    }

    public enum ExtraRewardType {
        MONEY,
        SKILL,
        STAT,
    }

    public void setRewardType(ExtraRewardType rewardType) {
        this.rewardType = rewardType;
    }

    @Override
    public String toString() {
        String reward = "";
        switch (rewardType) {
            case MONEY:
                reward = "Earn extra money";
                break;
            case SKILL:
                reward = "Learn an extra skill";
                break;
            case STAT:
                reward = "Gain an extra stat boost";
                break;
            default:
                break;
        }
        return type.toString() + "\n\nBonus reward:\n" + reward;
    }
}
