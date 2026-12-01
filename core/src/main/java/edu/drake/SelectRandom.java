package edu.drake;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

public class SelectRandom<T extends HasLevel> {
    private String[] selected;

    public SelectRandom(HashMap<String, T> skillOrItemMap, int playerLevel, int amount) {
        selected = new String[amount];
        ArrayList<T> eligible = new ArrayList<>();

        for (T candidate : skillOrItemMap.values()) {
            if (candidate.getLevel() <= playerLevel) {
                eligible.add(candidate);
            }
        }

        Collections.shuffle(eligible, new Random());
        while (eligible.size() < amount) {
            eligible.add(null);
        }

        for (int i=0; i<amount; i++) {
            if (eligible.get(i) != null) {
                selected[i] = eligible.get(i).getName();
            } else {
                selected[i] = null;
            }
        }
    }

    public SelectRandom(HashMap<String, T> skillOrItemMap, int playerLevel, int amount, ArrayList<String> excludeList) {
        selected = new String[amount];
        ArrayList<T> eligible = new ArrayList<>();

        for (T candidate : skillOrItemMap.values()) {
            if (candidate.getLevel() <= playerLevel & !excludeList.contains(candidate.getName())) {
                eligible.add(candidate);
            }
        }

        Collections.shuffle(eligible, new Random());
        while (eligible.size() < amount) {
            eligible.add(null);
        }

        for (int i=0; i<amount; i++) {
            if (eligible.get(i) != null) {
                selected[i] = eligible.get(i).getName();
            } else {
                selected[i] = null;
            }
        }
    }

    public String[] getSelected() {
        return selected;
    }
}
