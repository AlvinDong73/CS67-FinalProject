package edu.drake;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Scanner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Shop {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private String[] shopSlots = new String[9];
    private int level;
    private HashMap<String, Item> allItems;
    private HashMap<String, Skill> unlockableSkills;
    ArrayList<String> excludeList;
    private SelectRandom<Item> randomItems;
    private SelectRandom<Skill> randomSkills;
    private String[] randomItemsList, randomSkillsList;
    private Scanner input;

    public Shop() {
        try (InputStream input = Player.class.getResourceAsStream("/edu/drake/game_data.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: /edu/drake/game_data.json");
            }
            JsonNode rootNode = MAPPER.readTree(input);
            JsonNode itemData = rootNode.path("assets").path("items");

            allItems = new HashMap<>();
            Iterator<String> iter = itemData.fieldNames();
            while (iter.hasNext()) {
                String itemName = iter.next();
                Item currentItem = new Item(itemName);
                allItems.put(itemName, currentItem);
            }

        } catch (IOException e) {
            throw new IllegalStateException("Could not read /edu/drake/game_data.json", e);
        }

        input = new Scanner(System.in);
    }

    public void updateShop(Player player, SkillDatabase skillData) {
/* 
        Shop structure:
        1. hp heal (1: Medicine, 2-3: Quality medicine, 4-5: Expensive medicine)
        2. mp heal (1: Chakra drop, 2-3: Chakra pot, 4-5: Great chakra)
        3. random item
        4. random item
        5. random item
        6. random item
        7. random skill
        8. random skill
        9. random skill (next level)

        If no skills available, slot filled with null
        On level 5, slot 9 filled with normal skill
        Skill cost = level * 50
*/
        this.level = player.getLevel();

        // slots 1 and 2
        excludeList = new ArrayList<>();
        excludeList.add("Medicine");
        excludeList.add("Quality_medicine");
        excludeList.add("Expensive_medicine");
        excludeList.add("Chakra_drop");
        excludeList.add("Chakra_pot");
        excludeList.add("Great_chakra");
        
        if (this.level == 1) {
            shopSlots[0] = "Medicine";
            shopSlots[1] = "Chakra_drop";

        } else if (this.level < 4) {
            shopSlots[0] = "Quality_medicine";
            shopSlots[1] = "Chakra_pot";

        } else {
            shopSlots[0] = "Expensive_medicine";
            shopSlots[1] = "Great_chakra";
        }

        // slots 3 - 6
        randomItems = new SelectRandom<>(allItems, level, 4, excludeList);
        randomItemsList = randomItems.getSelected();

        for (int i=0; i<4; i++) {
            shopSlots[i+2] = randomItemsList[i];
        }

        // slots 7 - 9
        unlockableSkills = skillData.getUnlockableSkills(player.getSkills());
        randomSkills = new SelectRandom<>(unlockableSkills, level, 3);
        randomSkillsList = randomSkills.getSelected();
        excludeList = new ArrayList<>();

        for (int i=0; i<3; i++) {
            if (i != 2 | this.level == 5) {
                shopSlots[i+6] = randomSkillsList[i];
                excludeList.add(randomSkillsList[i]);

            } else {
                randomSkills = new SelectRandom<>(unlockableSkills, level + 1, 1, excludeList);
                randomSkillsList = randomSkills.getSelected();
                shopSlots[i+6] = randomSkillsList[0];
            }
        }
    }

    public void displayShop(Player player, SkillDatabase skillData) {
        while (true) {
            for (int i=0; i<shopSlots.length; i++) {
                System.out.println((i+1) + ". " + shopSlots[i]);
            }

            System.out.print("\nMake your selection (1-9): ");
            String choice = input.nextLine();

            if (choice.toLowerCase().equals("exit")) {
                break;
            } else if (choice.toLowerCase().equals("refresh")) {
                updateShop(player, skillData);
            }
        }
    }
}
