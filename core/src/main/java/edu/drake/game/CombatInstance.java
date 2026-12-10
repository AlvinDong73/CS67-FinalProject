package edu.drake.game;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import edu.drake.Combat;
import edu.drake.Enemy;
import edu.drake.Entity;
import edu.drake.Player;
import edu.drake.Skill;
import edu.drake.SkillDatabase;

public class CombatInstance {
    private List<Entity> allCombatants;
    private ArrayList<Enemy> allEnemies;
    private Player player;
    private int roundCount;
    private int combatantIndex;
    private CombatState state;
    
    public enum CombatState {
        WON,
        LOST,
        FIGHTING,
    }

    public CombatInstance(Player player, ArrayList<Enemy> enemiesList) {
        this.player = player;
        this.allEnemies = enemiesList;
        allCombatants = new ArrayList<>();
        allCombatants.add(player);
        allCombatants.addAll(enemiesList);
        roundCount = 0;
        combatantIndex = Integer.MAX_VALUE;
        state = CombatState.FIGHTING;
        recalcTurnOrder();
    }
    public List<Entity> getAllCombatants() {
        return allCombatants;
    }
    public static void appendToCombatLog(Table combatLog, String text) {
        combatLog.row();
        combatLog.add(new Label("> " + text, combatLog.getSkin().get("white", LabelStyle.class))).expandX().fillX().left().bottom().pad(5);
    }
    public static void appendToCombatLog(Table combatLog, ArrayList<String> allText) {
        for (String text : allText) {
            appendToCombatLog(combatLog, text);
        }
    }
    public void displayTurnOrder(Table combatLog) {
        String f = "";
        for (int i = 0; i < allCombatants.size(); i++) {
            f += allCombatants.get(i).getName();
            if (i != allCombatants.size() - 1) {
                f += ", ";
            }
        }
        appendToCombatLog(combatLog, "Turn Order: " + f);
    }
    /**
     * Handles all enemy decisions and the start of player turns, including stuns
     * @return true if it's the player action and they need to make a decision
     */
    public boolean processNextAction(Table combatLog, SkillDatabase db) {
        if (combatantIndex >= allCombatants.size() - 1) {
            combatantIndex = 0;
            roundCount++;
            appendToCombatLog(combatLog, "Round " + roundCount);
        } else {
            combatantIndex++;
        }
        boolean isPlayerAction = allCombatants.get(combatantIndex).getType().equals("player");
        if (!isPlayerAction) {
            Entity currentEnemy = allCombatants.get(combatantIndex);
            currentEnemy.clearGuard();
            currentEnemy.healOverTime();
            currentEnemy.clearAilment();
            currentEnemy.clearTempResistances();
            if (!currentEnemy.hasAilment().equals("null")) {
                appendToCombatLog(combatLog, currentEnemy.getName() + " is " + currentEnemy.hasAilment() + "!");;
                return false;
            }
            Skill currentSkill = null;
            do {
                int enemyChoiceIndex = MathUtils.random.nextInt(currentEnemy.getSkills().size());
                String enemyChoice = currentEnemy.getSkills().get(enemyChoiceIndex);
                if (enemyChoice.equals("Guard")) {
                    currentEnemy.guard();
                } else {
                    currentSkill = db.getSkill(enemyChoice);
                }
            } while ((currentSkill != null && currentSkill.getType().equals("passive")) || currentEnemy.isGuarding());
            if (currentEnemy.isGuarding()) {
                appendToCombatLog(combatLog, currentEnemy.getName() + " guards. (Incoming damage reduced until next turn)");
            } else if (currentSkill.getType().equals("buff")) {
                if (currentSkill.getName().equals("Silent_prayer")) {
                    for (Entity combatant : allCombatants) {
                        combatant.clearStatBuffs();
                        combatant.clearStatDebuffs();
                    }
                } else if (currentSkill.getSubType().equals("shield")) {
                    String[] skillEffect = currentSkill.getEffect().split(" ");
                    currentEnemy.addTempAffinity(skillEffect[1], Integer.valueOf(skillEffect[3]));

                } else {
                    for (Enemy enemy : allEnemies) {
                        Combat.useSkill(enemy, null, currentSkill);
                    }
                    appendToCombatLog(combatLog, (currentEnemy.getName() + " is using " + currentSkill.getName() + " on all enemies"));
                }
            } else {
                int numHits;
                if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                    numHits = MathUtils.random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                } else {
                    numHits = 1;
                }
                for (int j=0; j<numHits; j++) {
                    appendToCombatLog(combatLog, Combat.useSkill(currentEnemy, player, currentSkill));
                }
            }
            cullDeadEntities();
        } else {
            player.clearGuard();
            player.healOverTime();
            player.clearTempResistances();
            player.clearAilment();
            
            if (!player.hasAilment().equals("null")) {
                appendToCombatLog(combatLog, player.getName() + " is " + player.hasAilment() + "!");
                return false;
            }
        }
        return isPlayerAction;
    }
    public void processPlayerAction(Table combatLog, SkillDatabase db, String action) {
        if (action.equals("guard")) {
            appendToCombatLog(combatLog, player.getName() + " guards. (Incoming damage reduced until next turn)");
            player.guard();
        }
    }
    public void recalcTurnOrder() {
        allCombatants.sort((a, b) -> Double.compare(b.getAgility(), a.getAgility()));
    }
    public void cullDeadEntities() {
        allCombatants.removeIf(entity -> {
            boolean dead = entity.getHp() == 0;
            if (dead && entity.getType().equals("player")) {
                state = CombatState.LOST;
            }
            return dead;
        });
        if (state != CombatState.LOST && allCombatants.size() == 1 && allCombatants.get(0).getType().equals("player")) {
            state = CombatState.WON;
        }
    }
}
