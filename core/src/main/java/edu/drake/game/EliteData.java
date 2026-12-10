package edu.drake.game;

import java.util.ArrayList;

import com.badlogic.gdx.math.MathUtils;

import edu.drake.Enemy;
import edu.drake.Item;
import edu.drake.Main;
import edu.drake.Player;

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
        enemies = game.getSectors().get(floor - 1).getEliteEncounter();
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
        rewards.add(new SkillReward(3, player, player.getLevel() + 1, game.getDb()));
        switch (rewardType) {
            case SKILL:
                rewards.add(new SkillReward(3, player, player.getLevel() + 1, game.getDb()));
                break;
            case MONEY:
                rewards.add(new MoneyReward(player.getLevel() * 80));
                break;
            case STAT:
                StatReward r = new StatReward();
                r.setDoubled(true);
                rewards.add(r);
                break;
            default:
                break;
        }
    }
}
