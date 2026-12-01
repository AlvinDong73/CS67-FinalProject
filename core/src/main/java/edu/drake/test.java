package edu.drake;

import java.util.ArrayList;

public class test {
    public static void main(String[] args) {
        SkillDatabase skillData = new SkillDatabase();
        Player test = new Player("Anjemu");
/*
        // Player stats
        System.out.printf("\nHP: %d", test.getHp());

        System.out.printf("\nStrength before: %d", test.getStrength());
        test.increaseStrength();
        System.out.printf("\nStrength after: %d", test.getStrength());

        System.out.printf("\nVitality before: %d", test.getVitality());
        test.increaseVitality();
        System.out.printf("\nVitality after: %d", test.getVitality());
        System.out.printf("\nHP after: %d", test.getMaxHp());

        System.out.printf("\nMoney before: %d", test.getMoney());
        test.increaseMoney(50);
        System.out.printf("\nMoney after: %d\n", test.getMoney());

        // Player affinities
        System.out.println("\nAffinities before:" + test.getAffinities());
        test.setAffinity("phys", "resist");
        System.out.println("\nAffinities after:" + test.getAffinities());
        System.out.println("Phys resistance: " + test.checkResistance("phys"));

        test.addTempAffinity("magic", 1);
        System.out.println(test);
        test.clearTempResistances();
        System.out.println(test);

        // Player toString
        System.out.println(test);

        // Enemy stats
        Enemy testEnemy = new Enemy("Pixie");
        System.out.println();
        System.out.println("Enemy: " + testEnemy.getName());
        System.out.printf("HP: %d\n", testEnemy.getHp());
        System.out.printf("Strength: %d", testEnemy.getStrength());

        // Enemy skills
        System.out.println("Skills: " + testEnemy.getSkills());
        System.out.println("Check for Lunge: " + testEnemy.checkForSkill("Lunge"));
        System.out.println("Check for Dia: " + testEnemy.checkForSkill("Dia"));

        // Drops
        System.out.println("Drops list: " + testEnemy.getDrops());

        // Enemy toString
        System.out.println(testEnemy);

        // Skill data
        Skill testSkill = skillData.getSkill("Mana_bonus");
        System.out.println();
        System.out.println("Skill: " + testSkill.getName());
        System.out.println("Type: " + testSkill.getType());
        System.out.println("Effect: " + testSkill.getEffect());
        System.out.printf("Cost: %d\n", testSkill.getCost());
        System.out.println("Target: " + testSkill.getTarget());
        System.out.println("Min hits: " + testSkill.getMinHits() + "; Max hits: " + testSkill.getMaxHits());
        System.out.println("Additional effect: " + testSkill.getAddEffect() + " when " + testSkill.getAddEffectCondition());

        // canLearn
        System.out.println("Learned skills: " + testEnemy.getSkills());
        System.out.println("Can learn: " + testSkill.canLearn(testEnemy.getSkills()));

        // Learning skills
        System.out.printf("Max HP before: %d\n", test.getMaxHp());
        Skill lifeBonus = new Skill("life_bonus");
        lifeBonus.learnSkill(test);
        System.out.printf("Max HP after life bonus: %d\n", test.getMaxHp());
        test.increaseVitality();
        System.out.printf("Max HP after vit increase: %d\n", test.getMaxHp());

        System.out.println("Skills list before: " + test.getSkills());
        System.out.println("Active skills list before: " + test.getActiveSkills());
        Skill agi = new Skill("agi");
        agi.learnSkill(test);
        System.out.println("Skills list after: " + test.getSkills());
        System.out.println("Active skills list after: " + test.getActiveSkills());

        System.out.println("Affinities before: " + test.getAffinities());
        Skill nullPhys = new Skill("null_phys");
        nullPhys.learnSkill(test);
        System.out.println("\nAffinities after: " + test.getAffinities());
*/
        // Combat
        String[] testSkills = {"Lunge", "Agi", "Dia"};
        for (String skill : testSkills) {
            Skill currentSkill = skillData.getSkill(skill);
            currentSkill.learnSkill(test);
        }

        String[] testItems = {"Medicine", "Medicine", "Medicine", "Chakra_drop", "Chakra_drop"};
        for (String item: testItems) {
            test.addItem(item);
        }
/*
        ArrayList<Enemy> testEncounter = new ArrayList<Enemy>();
        testEncounter.add(new Enemy("Pixie"));
        testEncounter.add(new Enemy("Slime"));
        Combat.startCombat(test, testEncounter, skillData);

        // Items
        Item testItem = new Item("Medicine");
        System.out.println("Inventory before: " + test.getInventory());
        test.addItem(testItem.getName());
        test.addItem("medicine");
        test.addItem("Chakra_elixir");
        System.out.println("Inventory after (add item): " + test.getInventory());
        System.out.println("Use item " + test.useItem("Chakra_elixir").getName());
        System.out.println("Inventory after (use item): " + test.getInventory());
*/
        // Shop
        test.increaseMoney(500);
        Shop testShop = new Shop();
        testShop.updateShop(test, skillData);
        testShop.displayShop(test, skillData);

        System.out.println("Skills: " + test.getSkills());
        System.out.println(test.getInventory());
    }
}
