package edu.drake.game;

import java.util.ArrayList;

import com.badlogic.gdx.math.MathUtils;

import edu.drake.Enemy;
import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Player;

public class BossData extends CombatData {
    public BossData() {
        super();
        type = RoomType.BOSS;
        rewardType = ExtraRewardType.SKILL;
    }

    @Override
    public String toString() {
        return type.toString() + "\n\nBeat this boss to\nprogress to the\nnext sector";
    }

    @Override
    public void populateEnemies(int floor, Main game) {
        enemies = game.getSectors().get(floor - 1).getBossEncounter();
        initialized = true;
    }

    @Override
    public void populateRewards(int floor, Main game) {
        int totalMoney = 0;
        Player player = game.getRun().getPlayer();
        ArrayList<String> itemsGained = new ArrayList<>();
        for (Enemy enemy : enemies) {
            totalMoney += enemy.getMoney();
            int itemChance = MathUtils.random.nextInt(100);
            if (player.checkForSkill("Item_boost")) {
                if (itemChance < 95 && !enemy.getCommonDrop().equals("null")) {
                    itemsGained.add(enemy.getCommonDrop());
                }
            } else {
                if (itemChance < 75 && !enemy.getCommonDrop().equals("null")) {
                    itemsGained.add(enemy.getCommonDrop());
                }
            }

            itemChance = MathUtils.random.nextInt(100);
            if (player.checkForSkill("Item_boost")) {
                if (itemChance < 30 && !enemy.getRareDrop().equals("null")) {
                    itemsGained.add(enemy.getRareDrop());
                }
            } else {
                if (itemChance < 15 && !enemy.getRareDrop().equals("null")) {
                    itemsGained.add(enemy.getRareDrop());
                }
            }
        }
        if (player.checkForSkill("Money_amp")) {
            totalMoney *= 2;
        } else if (player.checkForSkill("Money_boost")) {
            totalMoney *= 1.5;
        }
        rewards.add(new MoneyReward(totalMoney));
        for (String item : itemsGained) {
            rewards.add(new ItemReward(new Item(item)));
        }
        rewards.add(new SkillReward(3, player, player.getLevel(), game.getDb()));
        switch (rewardType) {
            case SKILL:
                rewards.add(new SkillReward(3, player, player.getLevel(), game.getDb()));
                break;
            case MONEY:
                rewards.add(new MoneyReward(player.getLevel() * 50));
                break;
            case STAT:
                rewards.add(new StatReward());
                break;
            default:
                break;
        }
    }
}
