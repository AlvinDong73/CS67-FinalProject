package edu.drake.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import edu.drake.Main;
import edu.drake.Player;
import edu.drake.SelectRandom;

public class StatReward implements CombatReward, Serializable {
    private ArrayList<PossibleStatBuff> choices;
    private Optional<Integer> selected;
    private boolean isDoubled;
    private static ArrayList<PossibleStatBuff> allStatBuffs = new ArrayList<>(List.of(PossibleStatBuff.STR,PossibleStatBuff.MAG,PossibleStatBuff.VIT,PossibleStatBuff.AGI));

    public StatReward() {
        this.choices = SelectRandom.getRandomFromArrayList(allStatBuffs, 3);
        selected = Optional.empty();
    }
    public enum PossibleStatBuff {
        STR,
        MAG,
        VIT,
        AGI,
    }
    public void setSelection(int i) {
        selected = Optional.of(i);
    }
    public void setDoubled(boolean isDoubled) {
        this.isDoubled = isDoubled;
    }
    @Override
    public void collect(Player player, Main game) {
        if (selected.isEmpty()) {
            return;
        }
        for (int i = 0; i < getBuffAmount(); i++) {
            switch (choices.get(selected.get())) {
                case STR:
                    player.increaseStrength();
                    break;
                case MAG:
                    player.increaseMagic();
                    break;
                case VIT:
                    player.increaseVitality();
                    break;
                case AGI:
                    player.increaseAgility();
                    break;
                default:
                    break;
            }
        }
    }
    public int getBuffAmount() {
        if (isDoubled) {
            return 2;
        }
        return 1;
    }
    public String getStatDesc(PossibleStatBuff stat) {
        switch (stat) {
            case STR:
                return "Increase Strength by " + getBuffAmount();
            case MAG:
                return "Increase Magic by " + getBuffAmount();
            case VIT:
                return "Increase Vitality by " + getBuffAmount();
            case AGI:
                return "Increase Agility by " + getBuffAmount();
            default:
                return "ERROR";
        }
    }

    public ArrayList<PossibleStatBuff> getChoices() {
        return choices;
    }

    @Override
    public String toString() {
        if (isDoubled) {
            return "Choose 1 of 3 stats to increase twice";
        }
        return "Choose 1 of 3 stats to increase";
    }
}
