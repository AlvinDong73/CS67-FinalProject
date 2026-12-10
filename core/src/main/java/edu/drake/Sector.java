package edu.drake;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;

import com.badlogic.gdx.math.MathUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Sector {
    private String name;
    private int rooms;
    private ArrayList<ArrayList<String>> firstHalf;
    private ArrayList<ArrayList<String>> lastHalf;
    private ArrayList<ArrayList<String>> elites;
    private ArrayList<String> boss;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public Sector(String name) {
        try (InputStream input = Player.class.getResourceAsStream("/edu/drake/game_data.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: /edu/drake/game_data.json");
            }
            JsonNode rootNode = MAPPER.readTree(input);
            JsonNode sectorData = rootNode.path("assets").path("encounters").path(name);
            rooms = sectorData.get("rooms").asInt();
            this.name = name;
            firstHalf = new ArrayList<>();
            for (JsonNode encounter : sectorData.path("first_half")) {
                ArrayList<String> enemies = new ArrayList<>();
                Iterator<JsonNode> iter = encounter.elements();
                while (iter.hasNext()) {
                    enemies.add(iter.next().asText());
                }
                firstHalf.add(enemies);
            }
            lastHalf = new ArrayList<>();
            for (JsonNode encounter : sectorData.path("second_half")) {
                ArrayList<String> enemies = new ArrayList<>();
                Iterator<JsonNode> iter = encounter.elements();
                while (iter.hasNext()) {
                    enemies.add(iter.next().asText());
                }
                lastHalf.add(enemies);
            }
            elites = new ArrayList<>();
            for (JsonNode encounter : sectorData.path("elite")) {
                ArrayList<String> enemies = new ArrayList<>();
                Iterator<JsonNode> iter = encounter.elements();
                while (iter.hasNext()) {
                    enemies.add(iter.next().asText());
                }
                elites.add(enemies);
            }
            boss = new ArrayList<>();
            for (JsonNode encounter : sectorData.path("boss")) {
                ArrayList<String> enemies = new ArrayList<>();
                Iterator<JsonNode> iter = encounter.elements();
                while (iter.hasNext()) {
                    enemies.add(iter.next().asText());
                }
                boss.addAll(enemies);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read /edu/drake/game_data.json", e);
        }
    }

    public ArrayList<Enemy> getBossEncounter() {
        return asEnemyList(boss);
    }

    public ArrayList<Enemy> getEliteEncounter() {
        return asEnemyList(elites.get(MathUtils.random(elites.size() - 1)));
    }

    public ArrayList<Enemy> getNormalEncounter(int room) {
        if (room < rooms / 2) {
            return asEnemyList(firstHalf.get(MathUtils.random(firstHalf.size() - 1)));
        } else {
            return asEnemyList(lastHalf.get(MathUtils.random(lastHalf.size() - 1)));
        }
    }

    private ArrayList<Enemy> asEnemyList(ArrayList<String> stringList) {
        ArrayList<Enemy> returnList = new ArrayList<>();
        for (String enemyName : stringList) {
            returnList.add(new Enemy(enemyName));
        }
        return returnList;
    }

    public String getName() {
        return name;
    }

    public int getRooms() {
        return rooms;
    }

    public static void main(String[] args) {
        Sector s = new Sector("Antlia");
        System.out.println(s.getBossEncounter());
        System.out.println(s.getRooms());
    }
}
