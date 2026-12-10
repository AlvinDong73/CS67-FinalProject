package edu.drake.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import edu.drake.Combat;
import edu.drake.Enemy;
import edu.drake.Entity;
import edu.drake.Item;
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
        cullDeadEntities();
        return isPlayerAction;
    }
    public void processPlayerAction(Table combatLog, SkillDatabase db, String action) {
        if (action.equals("guard")) {
            appendToCombatLog(combatLog, player.getName() + " guards. (Incoming damage reduced until next turn)");
            player.guard();
            return;
        }
        String[] processed = action.split(" ");
        if (processed[0].equals("item")) {
            processItemAction(combatLog, db, processed);
        } else if (processed[0].equals("attack")) {
            Skill s = db.getSkill("Attack");
            Entity target = allCombatants.get(Integer.parseInt(processed[1]));
            appendToCombatLog(combatLog, Combat.useSkill(player, target, s));
        } else if (processed[0].equals("skill")) {
            Skill s = db.getSkill(processed[1]);
            if (s.getTarget().equals("single-target")) {
                int numHits;
                if (s.getMinHits() != s.getMaxHits()) {
                    numHits = MathUtils.random.nextInt(s.getMinHits(), s.getMaxHits());
                } else {
                    numHits = 1;
                }
                Entity target = allCombatants.get(Integer.parseInt(processed[2]));
                for (int j=0; j<numHits; j++) {
                    appendToCombatLog(combatLog, Combat.useSkill(player, target, s));
                }
            } else if (s.getTarget().equals("all")) {
                for (Entity e : allCombatants) {
                    if (e.getType().equals("enemy")) {
                        int numHits;
                        if (s.getMinHits() != s.getMaxHits()) {
                            numHits = MathUtils.random.nextInt(s.getMinHits(), s.getMaxHits());
                        } else {
                            numHits = 1;
                        }
                        for (int j=0; j<numHits; j++) {
                            appendToCombatLog(combatLog, Combat.useSkill(player, e, s));
                        }
                    }
                }
            } else if (s.getTarget().equals("random-target")) {
                int numHits = MathUtils.random.nextInt(s.getMinHits(), s.getMaxHits());
                for (int j=0; j<numHits; j++) {
                    Enemy currentEnemy = allEnemies.get(MathUtils.random.nextInt(allEnemies.size()));
                    appendToCombatLog(combatLog, Combat.useSkill(player, currentEnemy, s));
                }
            } else if (s.getTarget().equals("self")) {
                appendToCombatLog(combatLog, Combat.useSkill(player, null, s));
            } else if (s.getTarget().equals("universal")) { // Silent prayer
                for (Entity combatant : allCombatants) {
                    combatant.clearStatBuffs();
                    combatant.clearStatDebuffs();
                }
            }
            if (s.getType().equals("strength")) {
                double hpCost = s.getCost() / 100 * player.getMaxHp();
                if (player.checkForSkill("Apt_pupil")) {
                    hpCost *= 0.75;
                }
                player.increaseHP(-hpCost);

            } else {
                double mpCost = s.getCost();
                if (player.checkForSkill("Magic_mastery")) {
                    mpCost *= 0.75;
                }
                player.increaseMP(-mpCost);
            }
        }
    }
    /**
     * Handles an "item <ItemName> [targetIndex]" action. targetIndex indexes into allCombatants
     * and is only needed for single-target attack items.
     */
    private void processItemAction(Table combatLog, SkillDatabase db, String[] processed) {
        Item item = player.useItem(processed[1]);
        if (item == null) {
            appendToCombatLog(combatLog, player.getName() + " doesn't have " + processed[1] + "!");
            return;
        }
        appendToCombatLog(combatLog, player.getName() + " uses " + item.getName() + ".");
        boolean itemAmp = player.checkForSkill("Item_amp");

        if (item.getType().equals("attack")) {
            Skill s = db.getSkill(item.getSkillName());
            if (itemAmp) {
                s = upgradeItemSkill(db, s);
            }
            if (s.getTarget().equals("single-target")) {
                Entity target = allCombatants.get(Integer.parseInt(processed[2]));
                int numHits = rollHits(s);
                for (int j = 0; j < numHits; j++) {
                    appendToCombatLog(combatLog, Combat.useSkill(player, target, s));
                }
            } else if (s.getTarget().equals("all")) {
                for (Entity e : allCombatants) {
                    if (e.getType().equals("enemy")) {
                        int numHits = rollHits(s);
                        for (int j = 0; j < numHits; j++) {
                            appendToCombatLog(combatLog, Combat.useSkill(player, e, s));
                        }
                    }
                }
            } else if (s.getTarget().equals("random-target")) {
                List<Entity> aliveEnemies = new ArrayList<>();
                for (Entity e : allCombatants) {
                    if (e.getType().equals("enemy")) {
                        aliveEnemies.add(e);
                    }
                }
                int numHits = MathUtils.random.nextInt(s.getMinHits(), s.getMaxHits());
                for (int j = 0; j < numHits; j++) {
                    Entity target = aliveEnemies.get(MathUtils.random.nextInt(aliveEnemies.size()));
                    appendToCombatLog(combatLog, Combat.useSkill(player, target, s));
                }
            }

        } else if (item.getType().equals("buff")) {
            Skill s = db.getSkill(item.getSkillName());
            if (itemAmp) {
                s = upgradeItemSkill(db, s);
            }
            appendToCombatLog(combatLog, Combat.useSkill(player, null, s));

        } else if (item.getType().equals("debuff")) {
            Skill s = db.getSkill(item.getSkillName());
            if (itemAmp) {
                s = upgradeItemSkill(db, s);
            }
            for (Entity e : allCombatants) {
                if (e.getType().equals("enemy")) {
                    appendToCombatLog(combatLog, Combat.useSkill(player, e, s));
                }
            }

        } else if (item.getType().equals("shield")) {
            if (itemAmp) {
                player.upgradedAddTempAffinity(item.getSubType(), item.getDuration());
            } else {
                player.addTempAffinity(item.getSubType(), item.getDuration());
            }
            appendToCombatLog(combatLog, player.getName() + " is shielded against " + item.getSubType() + ".");

        } else if (item.getType().equals("recovery")) {
            if (item.getSubType().equals("hp")) {
                double amount = item.getEffectValue() / 100 * player.getMaxHp();
                if (itemAmp) {
                    amount *= 1.5;
                }
                player.increaseHP(amount);
                appendToCombatLog(combatLog, player.getName() + " recovers HP.");
            } else if (item.getSubType().equals("mp")) {
                double amount = item.getEffectValue() / 100 * player.getMaxMp();
                if (itemAmp) {
                    amount *= 1.5;
                }
                player.increaseMP(amount);
                appendToCombatLog(combatLog, player.getName() + " recovers MP.");
            } else {
                player.increaseHP(player.getMaxHp());
                player.increaseMP(player.getMaxMp());
                appendToCombatLog(combatLog, player.getName() + " is fully restored!");
            }
        }
        // "stat" items are already applied inside Player.useItem
    }
    private static int rollHits(Skill s) {
        if (s.getMinHits() != s.getMaxHits()) {
            return MathUtils.random.nextInt(s.getMinHits(), s.getMaxHits());
        }
        return 1;
    }
    /** Item_amp upgrades for skills cast through items. Returns the original skill if no upgrade exists. */
    private static Skill upgradeItemSkill(SkillDatabase db, Skill s) {
        String upgraded;
        switch (s.getName()) {
            // attack items
            case "Rampage":      upgraded = "Blight"; break;
            case "Rapid_needle": upgraded = "Blast_arrow"; break;
            case "Agilao":       upgraded = "Agidyne"; break;
            case "Maragi":       upgraded = "Maragion"; break;
            case "Bufula":       upgraded = "Bufudyne"; break;
            case "Mabufu":       upgraded = "Mabufula"; break;
            case "Zionga":       upgraded = "Ziodyne"; break;
            case "Mazio":        upgraded = "Mazionga"; break;
            case "Zanma":        upgraded = "Zandyne"; break;
            case "Mazan":        upgraded = "Mazanma"; break;
            case "Hama":         upgraded = "Hamaon"; break;
            case "Mahama":       upgraded = "Mahamaon"; break;
            case "Mudo":         upgraded = "Mudoon"; break;
            case "Mamudo":       upgraded = "Mamudoon"; break;
            case "Megido":       upgraded = "Megidolaon"; break;
            // buff items
            case "Tarukaja":     upgraded = "Charge"; break;
            case "Makakaja":     upgraded = "Concentrate"; break;
            case "Rakukaja":     upgraded = "Fortify"; break;
            // debuff items
            case "Tarunda":      upgraded = "War_cry"; break;
            case "Rakunda":      upgraded = "Acid_breath"; break;
            default:             return s;
        }
        return db.getSkill(upgraded);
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
    public Optional<Boolean> isCombatWon() {
        if (state == CombatState.FIGHTING) {
            return Optional.empty();
        }
        return Optional.of(state == CombatState.WON);
    }
}
