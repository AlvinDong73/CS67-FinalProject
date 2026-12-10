package edu.drake;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Item implements HasLevel, Serializable {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private String name;
    private String type, subtype;
    private int level;
    private int cost;
    private int capacity;
    private String[] effect;
    private double effectValue;
    private int duration;
    private String target;
    private int critChance, minHits, maxHits;
    private String skillName;

    public Item(String itemName) {
        this.name = Combat.capitalize(itemName);

        try (InputStream input = Player.class.getResourceAsStream("/edu/drake/game_data.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: /edu/drake/game_data.json");
            }

            JsonNode rootNode = MAPPER.readTree(input);
            JsonNode itemData = rootNode.get("assets").get("items").get(this.name);

            String[] typeSet = itemData.get("type").asText().split(" ");
            this.type = typeSet[0];
            this.subtype = typeSet[1];
            this.level = itemData.get("level").asInt();
            this.cost = itemData.get("cost").asInt();
            this.capacity = itemData.get("capacity").asInt();
            this.effect = itemData.get("effect").asText().split(" ");
            this.target = "self";

            switch (this.type) {
                case "recovery":
                    this.effectValue = Integer.valueOf(this.effect[0]);
                    break;

                case "shield":
                    this.duration = Integer.valueOf(this.effect[3]);
                    break;

                case "attack":
                    this.effectValue = Integer.valueOf(this.effect[0]);

                    if (this.effect.length > 3) {
                        this.target = this.effect[3];
                    } else {
                        this.target = "single-target";
                    }

                    if (this.effect.length > 4) {
                        this.critChance = Integer.valueOf(this.effect[4]);
                        this.minHits = Integer.valueOf(this.effect[8]);
                        this.maxHits = Integer.valueOf(this.effect[10]);
                    } else {
                        this.minHits = 1;
                        this.maxHits = 1;
                    }

                    this.effect = this.name.split("_");
                    if (this.effect.length > 2) {
                        this.skillName = "Rapid_needle";
                    } else {
                        this.skillName = Combat.capitalize(this.effect[0]);
                    }
                    break;

                case "buff": 
                    if (!this.subtype.equals("clear")) {
                        this.effectValue = Double.valueOf(this.effect[0]);
                    }
                    this.effect = this.name.split("_");
                    this.skillName = this.effect[0];
                    break;

                case "debuff":
                    this.target = "all";
                    if (!this.subtype.equals("clear")) {
                        this.effectValue = Double.valueOf(this.effect[0]);
                    }
                    this.effect = this.name.split("_");
                    this.skillName = this.effect[0];
                    break;
            }

        } catch (IOException e) {
            throw new IllegalStateException("Could not read /edu/drake/game_data.json", e);
        }
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public String getSubType() {
        return this.subtype;
    }

    public int getLevel() {
        return this.level;
    }

    public String getEffect() {
        String returnString = "";
        for (String component : this.effect) {
            returnString += component + " ";
        }
        return returnString;
    }

    public double getEffectValue() {
        return this.effectValue;
    }

    public int getCost() {
        return this.cost;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public String getTarget() {
        return this.target;
    }

    public int getCritChance() {
        return this.critChance;
    }

    public int getMinHits() {
        return this.minHits;
    }

    public int getMaxHits() {
        return this.maxHits;
    }

    public int getDuration() {
        return this.duration;
    }

    public String getSkillName() {
        return this.skillName;
    }
}
