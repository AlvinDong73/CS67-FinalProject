package edu.drake;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SkillDatabase {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private HashMap<String, Skill> allSkills;
    private ArrayList<Skill> initiallyAvailableSkills;

    public SkillDatabase() {
        try (InputStream input = Player.class.getResourceAsStream("/edu/drake/game_data.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing classpath resource: /edu/drake/game_data.json");
            }

            JsonNode rootNode = MAPPER.readTree(input);
            JsonNode skillData = rootNode.get("assets").get("skills");

            Iterator<String> iter = skillData.fieldNames();

            allSkills = new HashMap<>();
            initiallyAvailableSkills = new ArrayList<>();

            while (iter.hasNext()) {
                String name = iter.next();
                JsonNode data = skillData.get(name);

                Skill skill = new Skill(name, data);

                allSkills.put(name, skill);
            }

            for (Entry<String, Skill> kvPair : allSkills.entrySet()) {
                Skill s = kvPair.getValue();
                boolean noReqs = true;
                List<String> requirements = s.getRequirements().stream().flatMap(requirementSet -> requirementSet.stream()).toList();
                for (String requirement : requirements) {
//                    System.out.println(requirement);
                    allSkills.get(requirement).addParent(kvPair.getKey());
                    if (noReqs) {
                        noReqs = false;
                    }
                }
                if (noReqs) {
                    initiallyAvailableSkills.add(s);
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException("Could not read /edu/drake/game_data.json", e);
        }
    }

    public HashMap<String, Skill> getUnlockableSkills(ArrayList<String> playerSkills) {
        HashMap<String, Skill> unlockable = new HashMap<>();
        ArrayList<Skill> currentlyKnownSkills = new ArrayList<>();

        for (String skillName : playerSkills) {
            currentlyKnownSkills.add(getSkill(skillName));
        }

        for (Skill currentSkill : initiallyAvailableSkills) {
            unlockable.put(currentSkill.getName(), currentSkill);
        }
        
        for (Skill skill : currentlyKnownSkills) {
            skill.getParents().stream().map(s -> allSkills.get(s)).forEach(parent -> {
                if (parent.canLearn(currentlyKnownSkills.stream().map(s -> s.getOriginalID()).toList())) {
                    unlockable.put(parent.getName(), parent);
                }
            });
        }

        Set<String> knownIds = currentlyKnownSkills.stream()
            .map(Skill::getOriginalID)
            .collect(Collectors.toSet());
        unlockable.entrySet().removeIf(entry -> knownIds.contains(entry.getValue().getOriginalID()));
        return unlockable;
    }

    public ArrayList<Skill> getInitiallyAvailableSkills() {
        return initiallyAvailableSkills;
    }

    public Skill getSkill(String skillName) {
        return allSkills.get(Combat.capitalize(skillName));
    }

    public static void main(String[] args) {
        SkillDatabase db = new SkillDatabase();

        ArrayList<Skill> start = db.getInitiallyAvailableSkills();

        System.out.println(start);
        
//        System.out.println(db.getUnlockableSkills(start));
    }
}
