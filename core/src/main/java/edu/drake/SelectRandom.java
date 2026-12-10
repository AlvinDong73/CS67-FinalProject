package edu.drake;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

import com.badlogic.gdx.math.MathUtils;

public class SelectRandom<T extends HasLevel> implements Serializable {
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

    public static <K> ArrayList<K> getRandomFromArrayList(ArrayList<K> items, int picked) {
        ArrayList<K> ret = new ArrayList<>();
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            indices.add(i);   
        }
        for (int i = 0; i < picked; i++) {
            ret.add(items.get(indices.remove(MathUtils.random(indices.size() - 1))));
        }
        return ret;
    }

    public static <K, V> HashMap<K, V> getRandomFromHashMap(HashMap<K, V> items, int picked) {
        HashMap<K, V> ret = new HashMap<>();
        ArrayList<K> keys = new ArrayList<>();
        for (K key : items.keySet()) {
            keys.add(key);   
        }
        for (int i = 0; i < picked; i++) {
            K key = keys.remove(MathUtils.random(keys.size() - 1));
            ret.put(key, items.get(key));
        }
        return ret;
    }
}
