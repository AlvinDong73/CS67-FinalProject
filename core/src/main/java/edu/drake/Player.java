package edu.drake;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Player extends Entity {
    private int level;
    private int room;
    private HashMap<String, Integer> inventory;
    private ArrayList<String> activeSkills;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    
    public Player(String name) {
        try (InputStream input = Player.class.getResourceAsStream("/edu/drake/game_data.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: /edu/drake/game_data.json");
            }
            JsonNode rootNode = MAPPER.readTree(input);
            JsonNode baseStats = rootNode.path("assets").path("base_stats");

            this.type = "player";
            this.name = name;
            this.hp = baseStats.get("hp").asInt();
            this.max_hp = baseStats.get("max_hp").asInt();
            this.mp = baseStats.get("mp").asInt();
            this.max_mp = baseStats.get("max_mp").asInt();
            this.strength = baseStats.get("strength").asInt();
            this.magic = baseStats.get("magic").asInt();
            this.vitality = baseStats.get("vitality").asInt();
            this.agility = baseStats.get("agility").asInt();
            this.money = baseStats.get("money").asInt();
            this.skills = new ArrayList<>();
            this.skills.add("Attack");
            this.activeSkills = new ArrayList<>();
            this.activeSkills.add("Attack");
            this.inventory = new HashMap<>();
            this.level = 1;

            this.affinities = new HashMap<>();
            this.affinities.put("phys", "neutral");
            this.affinities.put("pierce", "neutral");
            this.affinities.put("fire", "neutral");
            this.affinities.put("ice", "neutral");
            this.affinities.put("elec", "neutral");
            this.affinities.put("wind", "neutral");
            this.affinities.put("light", "null");
            this.affinities.put("dark", "neutral");

            this.status_effects = new HashMap<>();
            this.status_effects.put("phys_attack", 1.0);
            this.status_effects.put("magic_attack", 1.0);
            this.status_effects.put("defense", 1.0);
            this.status_effects.put("dazed", 0.0);
            this.status_effects.put("frozen", 0.0);
            this.status_effects.put("shocked", 0.0);
            this.status_effects.put("heal_over_time", 0.0);
            this.status_effects.put("guarding", 0.0);

        } catch (IOException e) {
            throw new IllegalStateException("Could not read /edu/drake/game_data.json", e);
        }
    }

    public int getMp() {
        return this.mp;
    }

    public int getMaxMp() {
        return this.max_mp;
    }

    public void increaseMP(double amount) {
        this.mp += amount;
        if (this.mp > this.max_mp) {
            this.mp = this.max_mp;
        } else if (this.mp < 0) {
            this.mp = 0;
        }
    }

    public void increaseMaxHP(double percent) {
        this.max_hp += this.max_hp * percent;
    }

    public void increaseMaxMP(double percent) {
        this.max_mp += this.max_mp * percent;
    }

    public void increaseStrength() {
        this.strength++;
    }

    public void increaseMagic() {
        this.magic++;
        
        if (this.skills.contains("Mana_surge")) {
            this.max_mp += 15;
        } else if (this.skills.contains("Mana_gain")) {
            this.max_hp += 11;
        } else if (this.skills.contains("Mana_bonus")) {
            this.max_hp += 8;
        } else {
            this.max_hp += 5;
        }
    }

    public void increaseVitality() {
        this.vitality++;
        
        if (this.skills.contains("Life_surge")) {
            this.max_hp += 20;
        } else if (this.skills.contains("Life_gain")) {
            this.max_hp += 16;
        } else if (this.skills.contains("Life_bonus")) {
            this.max_hp += 13;
        } else {
            this.max_hp += 10;
        }
    }

    public void increaseAgility() {
        this.agility++;
    }

    public void increaseMoney(int amount) {
        this.money += amount;
    }

    public String getInventory() {
        if (this.inventory.isEmpty()) {
            return "Inventory is empty.";
        }

        String returnString = "Inventory:";
        for (String itemName : this.inventory.keySet()) {
            returnString += '\n' + itemName + ": " + this.inventory.get(itemName);
        }

        return returnString;
    }

    public void addItem(String itemName) {
        String item = Combat.capitalize(itemName);
        Item currentItem = new Item(item);
        
        if (!this.inventory.containsKey(item)) {
            this.inventory.put(item, 1);
        } else if (this.inventory.containsKey(item) & this.inventory.get(item) < currentItem.getCapacity()) {
            this.inventory.replace(item, this.inventory.get(item) + 1);
        } else {
            System.out.println("You are holding too many " + item + "s");
        }
    }

    public Item useItem(String item) {
        String itemName = Combat.capitalize(item);
        if (this.inventory.containsKey(itemName)) {
            if (!(itemName.equals("Lifesaving_medicine") | itemName.equals("Chakra_elixir"))) {
                this.inventory.replace(itemName, this.inventory.get(itemName) - 1);
                if (this.inventory.get(itemName) == 0) {
                    this.inventory.remove(itemName);
                }
            }

            Item currentItem = new Item(itemName);
            if (currentItem.getType().equals("stat")) {
                switch (currentItem.getSubType()) {
                    case "strength":
                        increaseStrength();
                        if (checkForSkill("Item_boost")) increaseStrength();
                        break;
                    
                    case "magic":
                        increaseMagic();
                        if (checkForSkill("Item_boost")) increaseMagic();
                        break;
                    
                    case "vitality":
                        increaseVitality();
                        if (checkForSkill("Item_boost")) increaseVitality();
                        break;
                    
                    case "agility":
                        increaseAgility();
                        if (checkForSkill("Item_boost")) increaseAgility();
                        break;
                }
            }
            return currentItem;

        } else {
            return null;
        }
    }

    public int checkForItem(String itemName) {
        if (this.inventory.containsKey(itemName)) {
            return this.inventory.get(itemName);
        } else {
            return 0;
        }
    }

    public void setAffinity(String element, String resistance) {
        this.affinities.replace(element, resistance);
    }

    public void addTempAffinity(String element, int duration) {
        String[] resistance;

        if (duration == 1) {
            ArrayList<String> elements = new ArrayList<>();

            if (element.equals("strength")) {
                elements.add("phys");
                elements.add("pierce");
            } else if (element.equals("magic")) {
                elements.add("fire");
                elements.add("ice");
                elements.add("elec");
                elements.add("wind");
                elements.add("light");
                elements.add("dark");
            }

            for (String currentElement : elements) {
                resistance = checkResistance(currentElement).split(" ");
                setAffinity(currentElement, "repel " + duration + " " + resistance[0]);
            }

        } else {
            resistance = checkResistance(element).split(" ");
            switch (resistance[0]) {
                case "neutral":
                    setAffinity(element, "resist " + duration + " " + resistance[0]);                
                    break;
        
                case "resist":
                    setAffinity(element, "null " + duration + " " + resistance[0]);
                    break;

                case "null":
                    setAffinity(element, "drain " + duration + " " + resistance[0]);
                    break;

                case "drain":
                    setAffinity(element, "repel " + duration + " " + resistance[0]);
                    break;
            }
        }
    }

    public void upgradedAddTempAffinity(String element, int duration) {
        String[] resistance;

        if (duration == 2) {
            ArrayList<String> elements = new ArrayList<>();

            if (element.equals("strength")) {
                elements.add("phys");
                elements.add("pierce");
            } else if (element.equals("magic")) {
                elements.add("fire");
                elements.add("ice");
                elements.add("elec");
                elements.add("wind");
                elements.add("light");
                elements.add("dark");
            }

            for (String currentElement : elements) {
                resistance = checkResistance(currentElement).split(" ");
                setAffinity(currentElement, "repel " + duration + " " + resistance[0]);
            }

        } else {
            resistance = checkResistance(element).split(" ");
            switch (resistance[0]) {
                case "neutral":
                    setAffinity(element, "null " + duration + " " + resistance[0]);                
                    break;
        
                case "resist":
                    setAffinity(element, "drain " + duration + " " + resistance[0]);
                    break;

                default:
                    setAffinity(element, "repel " + duration + " " + resistance[0]);
                    break;
            }
        }
    }

    public void clearTempResistances() {
        for (String element : elements) {
            String[] resistance = checkResistance(element).split(" ");
            if (resistance.length > 1) {
                int newDuration = Integer.valueOf(resistance[1]) - 1;
                if (newDuration == 0) {
                    setAffinity(element, resistance[2]);
                } else {
                    setAffinity(element, resistance[0] + " " + newDuration + " " + resistance[2]);
                }
            }
        }
    }

    public int getLevel() {
        return level;
    }

    public int getRoom() {
        return room;
    }

    public void addSkill(String skillName) {
        this.skills.add(skillName);
    }

    public ArrayList<String> getActiveSkills() {
        return activeSkills;
    }

    public void addActiveSkill(String skillName) {
        this.activeSkills.add(skillName);
    }

    public String toString() {
        return
            this.name + ": " + this.hp + "/" + this.max_hp + "HP " + this.mp + "/" + this.max_mp + "MP" +'\n' +
            "Phys attack: " + getStatBooster("phys_attack") + " | Magic attack: " + getStatBooster("magic_attack") + " | Defense: " + getStatBooster("defense") + "\n" +
            "St: " + this.strength + " | Ma: " + this.magic + " | Vi: " + this.vitality + " | Ag: " + this.agility + 
            this.getAffinities();
    }
    
    public void incrementRoom() {
        room++;
    }

    public void nextLevel() {
        room = 1;
        level++;
    }

    public String getLevelName() {
        switch (level) {
            case 1:
                return "Antlia";
            case 2:
                return "Bootes";
            case 3:
                return "Carina";
            case 4:
                return "Delphinus";
            case 5:
                return "Eridanus";
            default:
                return "ERROR";
        }
    }
}
