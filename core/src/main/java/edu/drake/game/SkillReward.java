package edu.drake.game;

import java.io.Serializable;
import java.util.Optional;

import com.badlogic.gdx.Game;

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
    public void collect(Player player, Game game) {
        if (selected.isEmpty()) {
            return;
        }
        player.addSkill(skillChoices[selected.get()]);
    }
    public void setSelection(int i) {
        selected = Optional.of(i);
    }
}
