package edu.drake;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import java.util.Random;

public class Combat {
    private static ArrayList<Entity> turnOrder;
    private static ArrayList<Enemy> aliveEnemies;
    private static String target;
    private static Entity currentEnemy;
    private static Skill currentSkill;
    private static Item currentItem;
    private static boolean allEnemiesDefeated;
    private static Scanner input;
    private static Random random = new Random();

    public static boolean startCombat(Player player, ArrayList<Enemy> enemiesList, SkillDatabase skillData) {
        allEnemiesDefeated = false;
        aliveEnemies = enemiesList;
        input = new Scanner(System.in);
        turnOrder = new ArrayList<Entity>();
        turnOrder.add(player);
        for (Enemy enemy : aliveEnemies) {
            turnOrder.add(enemy);
        }
        turnOrder.sort((a, b) -> Double.compare(b.getAgility(), a.getAgility()));

        while (player.getHp() > 0 && allEnemiesDefeated == false) {
            System.out.println("\nTurn order:");
            for (int i = 0; i<turnOrder.size(); i++) { // print turn order
                if (i == turnOrder.size() - 1) {
                    System.out.print(turnOrder.get(i).getName() + "\n");
                } else {
                    System.out.print(turnOrder.get(i).getName() + ", ");
                }
            }

            for (int i=0; i<turnOrder.size(); i++) { // actions
                if (turnOrder.get(i).getType().equals("player")) {
                    System.out.println("\n------ " + player.getName() + "'s turn ------");

                    player.clearGuard();
                    player.healOverTime();
                    player.clearTempResistances();
                    player.clearAilment();

                    if (!player.hasAilment().equals("null")) {
                        System.out.println(player.getName() + " is " + player.hasAilment() + "!");
                        continue;
                    }

                    String choice = "";
                    String[] choiceList;

                    do {
                        System.out.print("Select an action (attack, skill, item, defend, analyze): ");
                        choice = input.nextLine().toLowerCase();
                        choiceList = choice.split(" ");

                        if (choice.toLowerCase().equals("analyze")) {
                            System.out.println();
                            for (Entity combatant : turnOrder) {
                                System.out.println(combatant + "\n");
                            }
                        }

                        if (choice.toLowerCase().equals("skill") && choiceList.length == 1) {
                            System.out.println("Skills list: " + player.getActiveSkills());
                        }

                        if (choice.toLowerCase().equals("item") && choiceList.length == 1) {
                            System.out.println(player.getInventory());
                        }

                    } while (
                        choice.toLowerCase().equals("analyze") |
                        (choice.toLowerCase().equals("skill") && choiceList.length == 1) |
                        (choice.toLowerCase().equals("item") && choiceList.length == 1));

                    switch (choiceList[0]) {
                        case "attack":
                            currentSkill = new Skill("Attack");

                            if (choiceList.length > 1) {
                                target = capitalize(choiceList[1]);
                            } else {
                                System.out.print("Select target: ");
                                target = capitalize(input.nextLine());
                            }

                            for (Enemy enemy : aliveEnemies) {
                                if (enemy.getName().equals(target)) {
                                    currentEnemy = enemy;
                                }
                            }
                            
                            useSkill(player, currentEnemy, currentSkill);
                            break;

                        case "skill":
                            currentSkill = skillData.getSkill(choiceList[1]);

                            if (currentSkill.getTarget().equals("single-target")) {

                                if (choiceList.length > 2) {
                                    target = capitalize(choiceList[2]);
                                } else {
                                    System.out.print("Select target: ");
                                    target = capitalize(input.nextLine());
                                }

                                for (Enemy enemy : aliveEnemies) {
                                    if (enemy.getName().equals(target)) {
                                        currentEnemy = enemy;
                                    }
                                }

                                int numHits;
                                if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                                    numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                } else {
                                    numHits = 1;
                                }

                                for (int j=0; j<numHits; j++) {
                                    useSkill(player, currentEnemy, currentSkill);
                                }

                            } else if (currentSkill.getTarget().equals("all")) {
                                int numHits;
                                for (Enemy enemy : aliveEnemies) {
                                    if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                                        numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                    } else {
                                        numHits = 1;
                                    }

                                    for (int j=0; j<numHits; j++) {
                                        useSkill(player, enemy, currentSkill);
                                    }
                                }

                            } else if (currentSkill.getTarget().equals("random-target")) {
                                int numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                for (int j=0; j<numHits; j++) {
                                    currentEnemy = aliveEnemies.get(random.nextInt(aliveEnemies.size()));
                                    useSkill(player, currentEnemy, currentSkill);
                                }

                            } else if (currentSkill.getTarget().equals("self")) { // Buffs or healing
                                useSkill(player, null, currentSkill);

                            } else if (currentSkill.getTarget().equals("universal")) { // Silent prayer
                                for (Entity combatant : turnOrder) {
                                    combatant.clearStatBuffs();
                                    combatant.clearStatDebuffs();
                                }
                            }

                            if (currentSkill.getType().equals("strength")) {
                                double hpCost = currentSkill.getCost() / 100 * player.getMaxHp();
                                if (player.checkForSkill("Apt_pupil")) {
                                    hpCost *= 0.75;
                                }
                                player.increaseHP(-hpCost);

                            } else {
                                double mpCost = currentSkill.getCost();
                                if (player.checkForSkill("Magic_mastery")) {
                                    mpCost *= 0.75;
                                }
                                player.increaseMP(-mpCost);
                            }
                            break;

                        case "item":
                            String itemName = choiceList[1];
                            currentItem = player.useItem(itemName);

                            if (currentItem.getType().equals("attack")) {
                                currentSkill = skillData.getSkill(currentItem.getSkillName());

                                if (player.checkForSkill("Item_amp")) {
                                    switch (currentSkill.getName()) {
                                        case "Rampage":
                                            currentSkill = skillData.getSkill("Blight");
                                            break;

                                        case "Rapid_needle":
                                            currentSkill = skillData.getSkill("Blast_arrow");
                                            break;

                                        case "Agilao":
                                            currentSkill = skillData.getSkill("Agidyne");
                                            break;

                                        case "Maragi":
                                            currentSkill = skillData.getSkill("Maragion");
                                            break;

                                        case "Bufula":
                                            currentSkill = skillData.getSkill("Bufudyne");
                                            break;

                                        case "Mabufu":
                                            currentSkill = skillData.getSkill("Mabufula");
                                            break;

                                        case "Zionga":
                                            currentSkill = skillData.getSkill("Ziodyne");
                                            break;

                                        case "Mazio":
                                            currentSkill = skillData.getSkill("Mazionga");
                                            break;

                                        case "Zanma":
                                            currentSkill = skillData.getSkill("Zandyne");
                                            break;

                                        case "Mazan":
                                            currentSkill = skillData.getSkill("Mazanma");
                                            break;

                                        case "Hama":
                                            currentSkill = skillData.getSkill("Hamaon");
                                            break;

                                        case "Mahama":
                                            currentSkill = skillData.getSkill("Mahamaon");
                                            break;

                                        case "Mudo":
                                            currentSkill = skillData.getSkill("Mudoon");
                                            break;

                                        case "Mamudo":
                                            currentSkill = skillData.getSkill("Mamudoon");
                                            break;

                                        case "Megido":
                                            currentSkill = skillData.getSkill("Megidolaon");
                                            break;
                                    }
                                }

                                if (currentSkill.getTarget().equals("single-target")) {
                                    if (choiceList.length > 2) {
                                        target = capitalize(choiceList[2]);
                                    } else {
                                        System.out.print("Select target: ");
                                        target = capitalize(input.nextLine());
                                    }

                                    for (Enemy enemy : aliveEnemies) {
                                        if (enemy.getName().equals(target)) {
                                            currentEnemy = enemy;
                                        }
                                    }

                                    int numHits;
                                    if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                                        numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                    } else {
                                        numHits = 1;
                                    }

                                    for (int j=0; j<numHits; j++) {
                                        useSkill(player, currentEnemy, currentSkill);
                                    }

                                } else if (currentSkill.getTarget().equals("all")) {
                                    int numHits;
                                    for (Enemy enemy : aliveEnemies) {
                                        if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                                            numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                        } else {
                                            numHits = 1;
                                        }

                                        for (int j=0; j<numHits; j++) {
                                            useSkill(player, enemy, currentSkill);
                                        }
                                    }

                                } else if (currentSkill.getTarget().equals("random-target")) {
                                    int numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                                    for (int j=0; j<numHits; j++) {
                                        currentEnemy = aliveEnemies.get(random.nextInt(aliveEnemies.size()));
                                        useSkill(player, currentEnemy, currentSkill);
                                    }
                                }

                            } else if (currentItem.getType().equals("buff")) {
                                currentSkill = skillData.getSkill(currentItem.getSkillName());

                                if (player.checkForSkill("Item_amp")) {
                                    switch (currentSkill.getName()) {
                                        case "Tarukaja":
                                            currentSkill = skillData.getSkill("Charge");
                                            break;
                                        
                                        case "Makakaja":
                                            currentSkill = skillData.getSkill("Concentrate");
                                            break;
                                        
                                        case "Rakukaja":
                                            currentSkill = skillData.getSkill("Fortify");
                                            break;
                                    }
                                }
                                useSkill(player, null, currentSkill);

                            } else if (currentItem.getType().equals("debuff")) {
                                currentSkill = skillData.getSkill(currentItem.getSkillName());

                                if (player.checkForSkill("Item_amp")) {
                                    switch (currentSkill.getName()) {
                                        case "Tarunda":
                                            currentSkill = skillData.getSkill("War_cry");
                                            break;
                                        
                                        case "Rakunda":
                                            currentSkill = skillData.getSkill("Acid_breath");
                                            break;
                                    }
                                }

                                for (Enemy enemy : aliveEnemies) {
                                    currentEnemy = enemy;
                                    useSkill(player, currentEnemy, currentSkill);
                                }
                                    
                            } else if (currentItem.getType().equals("shield")) {
                                if (!player.checkForSkill("Item_amp")) {
                                    player.addTempAffinity(currentItem.getSubType(), currentItem.getDuration());
                                } else {
                                    player.upgradedAddTempAffinity(currentItem.getSubType(), currentItem.getDuration());
                                }

                            } else if (currentItem.getType().equals("recovery")) {
                                if (currentItem.getSubType().equals("hp")) {
                                    double amount = currentItem.getEffectValue() / 100 * player.getMaxHp();
                                    if (player.checkForSkill("Item_amp")) {
                                        amount *= 1.5;
                                    }
                                    player.increaseHP(amount);

                                } else if (currentItem.getSubType().equals("mp")) {
                                    double amount = currentItem.getEffectValue() / 100 * player.getMaxMp();
                                    if (player.checkForSkill("Item_amp")) {
                                        amount *= 1.5;
                                    }
                                    player.increaseMP(amount);

                                } else {
                                    player.increaseHP(player.getMaxHp());
                                    player.increaseMP(player.getMaxMp());
                                }
                            }
                            break;

                        case "defend":
                            System.out.println(player.getName() + " guards. (Incoming damage reduced until next turn)");
                            player.guard();
                            break;
                    }

                } else if (turnOrder.get(i).getType().equals("enemy")) {
                    currentEnemy = turnOrder.get(i);
                    if (currentEnemy.getHp() == 0) {
                        for (Enemy enemy : aliveEnemies) {
                            if (enemy.getHp() == 0) {
                                aliveEnemies.remove(enemy);
                            }
                        }

                        if (aliveEnemies.size() == 0) {
                            allEnemiesDefeated = true;
                        }

                        continue;
                    }

                    System.out.println("\n------ " + currentEnemy.getName() + "'s turn ------");
                    
                    currentEnemy.clearGuard();
                    currentEnemy.healOverTime();
                    currentEnemy.clearAilment();
                    currentEnemy.clearTempResistances();

                    if (!currentEnemy.hasAilment().equals("null")) {
                        System.out.println(currentEnemy.getName() + " is " + currentEnemy.hasAilment() + "!");
                        continue;
                    }

                    do {
                        int enemyChoiceIndex = random.nextInt(currentEnemy.getSkills().size());
                        String enemyChoice = currentEnemy.getSkills().get(enemyChoiceIndex);
                        if (enemyChoice.equals("Guard")) {
                            currentEnemy.guard();
                        } else {
                            currentSkill = skillData.getSkill(enemyChoice);
                        }
                    } while (!currentSkill.getType().equals("passive") | !currentEnemy.isGuarding());

                    if (currentEnemy.isGuarding()) {
                        System.out.println(currentEnemy.getName() + " guards. (Incoming damage reduced until next turn)");

                    } else if (currentSkill.getType().equals("buff")) {
                        if (currentSkill.getName().equals("Silent_prayer")) {
                            for (Entity combatant : turnOrder) {
                                combatant.clearStatBuffs();
                                combatant.clearStatDebuffs();
                            }

                        } else if (currentSkill.getSubType().equals("shield")) {
                            String[] skillEffect = currentSkill.getEffect().split(" ");
                            currentEnemy.addTempAffinity(skillEffect[1], Integer.valueOf(skillEffect[3]));

                        } else {
                            for (Enemy enemy : aliveEnemies) {
                                useSkill(enemy, null, currentSkill);
                            }
                        }

                    } else {
                        int numHits;
                        if (currentSkill.getMinHits() != currentSkill.getMaxHits()) {
                            numHits = random.nextInt(currentSkill.getMinHits(), currentSkill.getMaxHits());
                        } else {
                            numHits = 1;
                        }

                        for (int j=0; j<numHits; j++) {
                            useSkill(currentEnemy, player, currentSkill);
                        }
                    }
                }
            }
        }

        if (allEnemiesDefeated == true) {
            String resultString = "Victory! " + player.getName() + " got $";
            int moneyGained = 0;
            ArrayList<String> itemsGained = new ArrayList<>();

            for (Enemy enemy : enemiesList) {
                moneyGained += enemy.getMoney();
                
                int itemChance = random.nextInt(100);
                if (player.checkForSkill("Item_boost")) {
                    if (itemChance < 95 && !enemy.getCommonDrop().equals("null")) {
                        itemsGained.add(enemy.getCommonDrop());
                    }
                } else {
                    if (itemChance < 75 && !enemy.getCommonDrop().equals("null")) {
                        itemsGained.add(enemy.getCommonDrop());
                    }
                }

                itemChance = random.nextInt(100);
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
                moneyGained *= 2;
            } else if (player.checkForSkill("Money_boost")) {
                moneyGained *= 1.5;
            }

            System.out.println(resultString + moneyGained);
            player.increaseMoney(moneyGained);

            for (String item : itemsGained) {
                System.out.println(item + " x1");
                player.addItem(item);
            }

            return true;

        } else {
            System.out.println("You died.");
            return false;
        }
    }

    public static ArrayList<String> useSkill(Entity attacker, Entity receiver, Skill skill) {
        ArrayList<String> logs = new ArrayList<>();
        if (receiver == null) {
            logs.add(attacker.getName() + " is using " + skill.getName());
            System.out.println(attacker.getName() + " is using " + skill.getName());
        } else {
            logs.add(attacker.getName() + " is using " + skill.getName() + " on " + receiver.getName());
            System.out.println(attacker.getName() + " is using " + skill.getName() + " on " + receiver.getName());
        }

        String[] effect = skill.getEffect().split(" ");

        if (skill.getSubType().equals("recovery")) {
            int amount = Integer.valueOf(effect[0]);

            if (effect.length > 2) { // recarm & samarecarm
                attacker.addHealOverTime(amount, 3);
            } else if (attacker.checkForSkill("Heal_amp")) { // else check for boosts
                attacker.increaseHP(amount * 1.5);
                attacker.setStatBooster("defense", 0.25);
            } else if (attacker.checkForSkill("Heal_boost")) {
                attacker.increaseHP(amount * 1.25);
            } else {
                attacker.increaseHP(amount);
            }

        } else if (skill.getType().equals("buff") || skill.getType().equals("debuff")) {
            if (skill.getSubType().equals("clear")) {
                if (receiver == null) { // dekunda
                    attacker.clearStatDebuffs();
                } else { // dekaja
                    receiver.clearStatBuffs();
                }

            } else if (receiver == null) { // buffs
                attacker.setStatBooster(effect[1], Double.valueOf(effect[0]));
            } else { // debuffs
                receiver.setStatBooster(effect[1], Double.valueOf(effect[0]));
            }

        } else {
            logs.addAll(calculateDamage(attacker, receiver, skill));
        }
        return logs;
    }

    public static ArrayList<String> calculateDamage(Entity attacker, Entity receiver, Skill skill) {
        ArrayList<String> logs = new ArrayList<>();
        int basePower = Integer.valueOf(skill.getEffect().split(" ")[0]);
        if (skill.getAddEffectCondition() != null) {
            if (skill.getAddEffectCondition().equals("ailment") && !receiver.hasAilment().equals("null")) {
                basePower += Integer.valueOf(skill.getAddEffect());
            } else if (receiver.hasAilment(skill.getAddEffectCondition())) {
                basePower += Integer.valueOf(skill.getAddEffect());
            }
        }
        
        double amplifier = 1;
        int dazeChance = 0;
        int freezeChance = 0;
        int shockChance = 0;

        if (skill.getType().equals("strength")) {
            amplifier = attacker.getStrength() / receiver.getVitality();
            if (amplifier > 1.5) {
                amplifier = 1.5;
            } else if (amplifier < .5) {
                amplifier = .5;
            }

            double critChance = skill.getCritChance();
            if (attacker.checkForSkill("Crit_amp")) {
                critChance *= 1.4;
            } else if (attacker.checkForSkill("Crit_boost")) {
                critChance *= 1.2;
            }

            int critRoll = random.nextInt(100);
            if (critRoll < critChance) {
                System.out.println("CRITICAL!");
                logs.add("CRITICAL!");
                if (attacker.checkForSkill("Apt_pupil")) {
                    amplifier += 1.5;
                } else {
                    amplifier += 1;
                }
            }

            amplifier += attacker.getStatBooster("phys_attack") - 1;

            if (skill.getSubType().equals("phys") & attacker.checkForSkill("Daze_boost")) {
                dazeChance = 10;
            }

        } else if (skill.getType().equals("magic")) {
            amplifier = attacker.getMagic() / receiver.getVitality();
            if (amplifier > 1.5) {
                amplifier = 1.5;
            } else if (amplifier < .5) {
                amplifier = .5;
            }

            if (attacker.checkForSkill("Magic_mastery")) {
                amplifier += .5;
            }

            amplifier += attacker.getStatBooster("magic_attack") - 1;

            if (skill.getSubType().equals("ice") & attacker.checkForSkill("Freeze_boost")) {
                freezeChance = 10;
                if (attacker.checkForSkill("Ice_amp")) {
                    freezeChance += 10;
                }
            } else if (skill.getSubType().equals("elec") & attacker.checkForSkill("Shock_boost")) {
                shockChance = 10;
                if (attacker.checkForSkill("Elec_amp")) {
                    freezeChance += 10;
                }
            }
        }

        if (attacker.checkForSkill(capitalize(skill.getSubType()) + "_amp")) {
            amplifier += .4;
        } else if (attacker.checkForSkill(capitalize(skill.getSubType()) + "_boost")) {
            amplifier += .2;
        }

        if (attacker.checkForSkill("Ailment_boost")) {
            dazeChance *= 1.5;
            freezeChance *= 1.5;
            shockChance *= 1.5;
        }

        amplifier -= receiver.getStatBooster("defense") - 1;

        double damage = basePower * amplifier;
        if (attacker.getType().equals("enemy")) {
            damage *= .5;
        }

        String element = skill.getSubType();
        String affinity;
        if (element.equals("non-elemental")) {
            affinity = "neutral";
            if (attacker.checkForSkill("Almighty_boost")) {
                amplifier += .2;
            }

        } else {
            String[] affinitySet = receiver.checkResistance(element).split(" ");
            affinity = affinitySet[0];
        }

        if (receiver.isGuarding()) {
            damage *= 0.5;
            if (affinity.equals("weak")) {
                affinity = "neutral";
            }
        }

        switch (affinity) {
            case "weak":
                damage *= 1.5;
                receiver.increaseHP(-damage);
                System.out.println("WEAK! " + attacker.getName() + " hits for " + (int) damage + " damage.");
                logs.add("WEAK! " + attacker.getName() + " hits for " + (int) damage + " damage.");
                dazeChance *= 1.5;
                freezeChance *= 1.5;
                shockChance *= 1.5;
                break;
        
            case "resist":
                damage *= 0.5;
                receiver.increaseHP(-damage);
                System.out.println("RESIST. " + attacker.getName() + " hits for " + (int) damage + " damage.");
                logs.add("RESIST. " + attacker.getName() + " hits for " + (int) damage + " damage.");
                dazeChance *= 0.5;
                freezeChance *= 0.5;
                shockChance *= 0.5;
                break;

            case "null":
                System.out.println("NULL. " + attacker.getName() + " hits for 0 damage.");
                logs.add("NULL. " + attacker.getName() + " hits for 0 damage.");
                break;

            case "drain":
                receiver.increaseHP(damage);
                System.out.println("DRAIN. " + receiver.getName() + " heals for " + (int) damage + " damage.");
                logs.add("DRAIN. " + receiver.getName() + " heals for " + (int) damage + " damage.");
                break;

            case "repel":
                String attackerAffinity = attacker.checkResistance(skill.getSubType());
                switch (attackerAffinity) {
                    case "weak":
                        damage *= 1.5;
                        attacker.increaseHP(-damage);
                        System.out.println("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        logs.add("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        break;
                
                    case "resist":
                        damage *= 0.5;
                        attacker.increaseHP(-damage);
                        System.out.println("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        logs.add("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        break;

                    case "neutral":
                        attacker.increaseHP(-damage);
                        System.out.println("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        logs.add("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        break;
                    
                    case "drain":
                        attacker.increaseHP(damage);
                        System.out.println("REPEL! " + attacker.getName() + " heals for " + (int) damage + " damage.");
                        logs.add("REPEL! " + attacker.getName() + " is hit for " + (int) damage + " damage.");
                        break;
                    
                    default: // null or repel
                        System.out.println("REPEL! " + attacker.getName() + " is hit for 0 damage.");
                        logs.add("REPEL! " + attacker.getName() + " is hit for 0 damage.");
                        break;
                }
                break;

            default: // neutral
                receiver.increaseHP(-damage);
                System.out.println(attacker.getName() + " hits for " + (int) damage + " damage.");
                logs.add(attacker.getName() + " hits for " + (int) damage + " damage.");
                break;
        }

        int ailmentChance = random.nextInt(100);
        if (ailmentChance < dazeChance) {
            receiver.inflictAilment("dazed");
        } else if (ailmentChance < freezeChance) {
            receiver.inflictAilment("freeze");
        } else if (ailmentChance < shockChance) {
            receiver.inflictAilment("shock");
        }
        return logs;
    }

    public static String capitalize(String text) {
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + 
            text.substring(1).toLowerCase(Locale.ROOT);
    }
}