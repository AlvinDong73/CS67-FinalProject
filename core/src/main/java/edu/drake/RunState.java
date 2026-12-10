package edu.drake;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import edu.drake.game.BossData;
import edu.drake.game.CombatData;
import edu.drake.game.EliteData;
import edu.drake.game.RoomData;
import edu.drake.game.RoomType;
import edu.drake.game.ShopData;
import edu.drake.game.CombatData.ExtraRewardType;

public class RunState implements Serializable {
    private Player player;
    private RoomData left;
    private RoomData right;
    private RoomData current;
    private boolean seenRandomShop;

    public void setSeenRandomShop(boolean seenRandomShop) {
        this.seenRandomShop = seenRandomShop;
    }

    public RunState(String name, Main game) {
        player = new Player(name);
        String[] starting = new SelectRandom<Skill>(game.getDb().getUnlockableSkills(player.getSkills()), 1, 3).getSelected();
        for (String skill : starting) {
            Skill s = game.getDb().getSkill(skill);
            s.learnSkill(player);
        }
        seenRandomShop = false;
        current = new CombatData(ExtraRewardType.SKILL);
        setRooms(game);
    }

    public RoomData generateRoom(Main game, ExtraRewardType rewardType) {
        // player.getRoom checks which floor the player was coming from

        // Player initially starts on floor 0 (or 10 if coming from a previous Boss)
        // Then the player gets incremented to room 1
        // The game then needs to produce the room types for room 2

        // If you went from room 8 to room 9, the game needs to generate
        // room 10 as a boss room
        if (player.getRoom() == player.getRoomsPerLevel(game) - 2) {
            return new BossData();
        }
        if (MathUtils.random() < 0.05 && !seenRandomShop && player.getRoom() > 2) {
            seenRandomShop = true;
            return new ShopData();
        }
        return generateCombatRoom(rewardType, false);
    }

    public RoomData generateRoom(Main game, ExtraRewardType rewardType, boolean noElites) {
        if (player.getRoom() == player.getRoomsPerLevel(game) - 2) {
            return new BossData();
        }
        if (MathUtils.random() < 0.1 && !seenRandomShop && player.getRoom() > 2) {
            seenRandomShop = true;
            return new ShopData();
        }
        return generateCombatRoom(rewardType, noElites);
    }

    public CombatData generateCombatRoom(ExtraRewardType rewardType, boolean noElites) {
        if (MathUtils.random() < 0.2 && !noElites) {
            return new EliteData(rewardType);
        } else {
            return new CombatData(rewardType);
        }
    }

    public void setRooms(Main game) {
        List<ExtraRewardType> choices = new ArrayList<>(Arrays.asList(ExtraRewardType.MONEY,
                ExtraRewardType.SKILL,
                ExtraRewardType.STAT));

        ExtraRewardType r1 = choices.remove(MathUtils.random(2));
        ExtraRewardType r2 = choices.remove(MathUtils.random(1));

        if (player.getRoom() == player.getRoomsPerLevel(game) - 2) {
            left = generateRoom(game, r1);
            right = null;
        } else if (player.getRoom() == player.getRoomsPerLevel(game) - 3) {
            left = new ShopData();
            seenRandomShop = true;
            right = generateRoom(game, r1);
        } else {
            left = generateRoom(game, r1);
            if (left.getType() == RoomType.ELITE) {
                right = generateRoom(game, r2, true);
            } else {
                right = generateRoom(game, r2);
            }
        }
    }

    public RoomData getCurrent() {
        return current;
    }

    public void setCurrent(RoomData current) {
        this.current = current;
    }

    public RoomData getLeft() {
        return left;
    }

    public RoomData getRight() {
        return right;
    }

    public Player getPlayer() {
        return player;
    }
}
