package edu.drake.game;

import java.io.Serializable;
import java.util.Optional;

import edu.drake.Main;
import edu.drake.Player;
import edu.drake.SelectRandom;
import edu.drake.SkillDatabase;

public class SkillReward implements CombatReward, Serializable {
    private Optional<Integer> selected;
    private String[] skillChoices;

    public SkillReward(int choices, Player p, int level, SkillDatabase db) {
        skillChoices = new SelectRandom<>(db.getUnlockableSkills(p.getSkills()), level, choices).getSelected();
        selected = Optional.empty();
    }
    @Override
    public void collect(Player player, Main game) {
        if (selected.isEmpty()) {
            return;
        }
        game.getDb().getSkill(skillChoices[selected.get()]).learnSkill(player);
    }
    public void setSelection(int i) {
        selected = Optional.of(i);
    }

    public String[] getSkillChoices() {
        return skillChoices;
    }

    @Override
    public String toString() {
        return "Choose 1 of " + skillChoices.length + " skills to learn";
    }
}
