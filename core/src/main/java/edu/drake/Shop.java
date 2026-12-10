package edu.drake;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Shop implements Serializable {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private String[] shopSlots = new String[9];
    private int level;
    private HashMap<String, Item> allItems;
    private HashMap<String, Skill> unlockableSkills;
    ArrayList<String> excludeList;
    private SelectRandom<Item> randomItems;
    private SelectRandom<Skill> randomSkills;
    private String[] randomItemsList, randomSkillsList;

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

    /* ---------- Non-console API used by the GUI (ShopRoom) ---------- */

    public enum PurchaseResult {
        SUCCESS,
        UNAVAILABLE,
        INSUFFICIENT_FUNDS,
        AT_CAPACITY
    }

    private int refreshCount = 0;

    public int getSlotCount() {
        return shopSlots.length;
    }

    /** Name of the item/skill in a slot, or null if the slot is empty. */
    public String getSlot(int index) {
        return shopSlots[index];
    }

    /** Slots 0-5 hold items, slots 6-8 hold skills. */
    public boolean isSkillSlot(int index) {
        return index >= 6;
    }

    public int getCost(int index, SkillDatabase skillData) {
        String name = shopSlots[index];
        if (name == null) {
            return 0;
        }
        if (isSkillSlot(index)) {
            return skillData.getSkill(name).getLevel() * 50;
        }
        return new Item(name).getCost();
    }

    /** Checks whether a slot can be bought, without changing any state. */
    public PurchaseResult canBuy(int index, Player player, SkillDatabase skillData) {
        String name = shopSlots[index];
        if (name == null) {
            return PurchaseResult.UNAVAILABLE;
        }
        if (getCost(index, skillData) > player.getMoney()) {
            return PurchaseResult.INSUFFICIENT_FUNDS;
        }
        if (!isSkillSlot(index) && player.checkForItem(name) >= new Item(name).getCapacity()) {
            return PurchaseResult.AT_CAPACITY;
        }
        return PurchaseResult.SUCCESS;
    }

    /** Buys the item/skill in a slot if possible. Skills are removed from the shop once bought. */
    public PurchaseResult buy(int index, Player player, SkillDatabase skillData) {
        PurchaseResult result = canBuy(index, player, skillData);
        if (result != PurchaseResult.SUCCESS) {
            return result;
        }
        String name = shopSlots[index];
        int cost = getCost(index, skillData);
        if (isSkillSlot(index)) {
            skillData.getSkill(name).learnSkill(player);
            shopSlots[index] = null;
        } else {
            player.addItem(name);
        }
        player.increaseMoney(-cost);
        return result;
    }

    /** Cost of the next refresh: the first is free, then each costs 10 more. */
    public int getRefreshCost() {
        return refreshCount * 10;
    }

    /** Rerolls the shop's stock. Returns false if the player can't afford it. */
    public boolean refresh(Player player, SkillDatabase skillData) {
        int cost = getRefreshCost();
        if (cost > player.getMoney()) {
            return false;
        }
        player.increaseMoney(-cost);
        refreshCount++;
        updateShop(player, skillData);
        return true;
    }

    public void displayShop(Player player, SkillDatabase skillData) {
        int refreshCounter = 0;
        while (true) {
            for (int i=0; i<shopSlots.length; i++) {
                String itemName;
                int cost, capacity;

                if (shopSlots[i] == null) {
                    System.out.println((i+1) + ". none");
                    continue;

                } else if (i < 6) {
                    itemName = shopSlots[i];
                    Item currentItem = new Item(itemName);
                    cost = currentItem.getCost();
                    capacity = currentItem.getCapacity();
                    System.out.println((i+1) + ". " + itemName + "  $" + cost + "   " + player.checkForItem(itemName) + "/" + capacity);

                } else {
                    itemName = shopSlots[i];
                    Skill currentSkill = skillData.getSkill(itemName);
                    cost = currentSkill.getLevel() * 50;
                    System.out.println((i+1) + ". " + itemName + "  $" + cost);
                }
            }

            System.out.print("\nMake your selection ($" + player.getMoney() + ", refresh cost: " + refreshCounter*10 + "): ");
            String choice = "input.nextLine()";

            if (choice.toLowerCase().equals("exit")) {
                break;

            } else if (choice.toLowerCase().equals("refresh")) {
                updateShop(player, skillData);
                player.increaseMoney(-refreshCounter * 10);
                refreshCounter++;

            } else {
                int shopIndex = Integer.valueOf(choice) - 1;
                String shopSelection = shopSlots[shopIndex];

                if (shopSlots[shopIndex] == null) {
                    System.out.println("Item unavailable.\n");
                    continue;

                } else if (shopIndex < 6) {
                    Item currentItem = new Item(shopSelection);

                    if (currentItem.getCost() > player.getMoney()) {
                        System.out.println("You do not have enough money.\n");
                        continue;
                    }

                    if (player.checkForItem(shopSelection) == currentItem.getCapacity()) {
                        System.out.println("You are holding too many " + shopSelection + "s.\n");
                        continue;
                    }

                    System.out.print("Buying " + shopSelection + ". Confirm? ");
                    String confirmation = "input.nextLine()";
                    if (confirmation.toLowerCase().equals("yes")) {
                        player.addItem(shopSelection);
                        player.increaseMoney(-currentItem.getCost());
                        System.out.println();
                        continue;
                    } else {
                        continue;
                    }

                } else {
                    Skill currentSkill = skillData.getSkill(shopSelection);
                    int cost = currentSkill.getLevel() * 50;

                    if (cost > player.getMoney()) {
                        System.out.println("You do not have enough money.\n");
                        continue;
                    }

                    System.out.print("Buying " + shopSelection + ". Confirm? ");
                    String confirmation = "input.nextLine()";
                    if (confirmation.toLowerCase().equals("yes")) {
                        currentSkill.learnSkill(player);
                        player.increaseMoney(-cost);
                        shopSlots[shopIndex] = null;
                        System.out.println();
                        continue;
                    } else {
                        continue;
                    }
                }
            }
        }
    }
}
