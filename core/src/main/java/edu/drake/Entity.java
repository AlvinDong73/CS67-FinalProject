package edu.drake;
import java.util.HashMap;
import java.io.Serializable;
import java.util.ArrayList;

public abstract class Entity implements Serializable {
    protected String type;
    protected String name;
    protected int hp;
    protected int max_hp;
    protected int mp;
    protected int max_mp;
    protected int strength;
    protected int magic;
    protected int vitality;
    protected int agility;
    protected int money;
    protected ArrayList<String> skills;
    protected HashMap<String, String> affinities;
    protected HashMap<String, Double> status_effects;
    protected static String[] elements = {"phys", "pierce", "fire", "ice", "elec", "wind", "light", "dark"};
    protected static String[] stats = {"phys_attack", "magic_attack", "defense"};

    public String getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }

    public int getHp() {
        return this.hp;
    }

    public void increaseHP(double amount) {
        this.hp += amount;
        if (this.hp > this.max_hp) {
            this.hp = this.max_hp;
        } else if (this.hp < 0) {
            this.hp = 0;
        }
    }

    public int getMaxHp() {
        return this.max_hp;
    }

    public double getStrength() {
        return this.strength;
    }

    public double getMagic() {
        return this.magic;
    } 

    public double getVitality() {
        return this.vitality;
    }

    public double getAgility() {
        return this.agility;
    }

    public int getMoney() {
        return this.money;
    }

    public ArrayList<String> getSkills() {
        return this.skills;
    }

    public boolean checkForSkill(String skillName) {
        return this.skills.contains(skillName);
    }

    public String getAffinities() {
        String returnString = "";
        for (String element : elements) {
            String[] affinitySet = this.affinities.get(element).split(" ");
            returnString += "\n" + Combat.capitalize(element) + ": " + affinitySet[0];
        }
        return returnString;
    }

    public String checkResistance(String element) {
        return this.affinities.get(element);
    }

    public double getStatBooster(String stat) {
        return this.status_effects.get(stat);
    }

    public void setStatBooster(String stat, double amount) {
        if (stat.equals("attack")) {
            this.status_effects.replace("phys_attack", this.status_effects.get("phys_attack") + amount);
            this.status_effects.replace("magic_attack", this.status_effects.get("magic_attack") + amount);
        } else {
            this.status_effects.replace(stat, this.status_effects.get(stat) + amount);
        }

        for (String statToCheck : stats) {
            if (this.status_effects.get(statToCheck) > 1.5) {
                this.status_effects.replace(statToCheck, 1.5);
            } else if (this.status_effects.get(statToCheck) < 0.5) {
                this.status_effects.replace(statToCheck, 0.5);
            }
        }
    }

    public void clearStatBuffs() {
        for (String statToCheck : stats) {
            if (this.status_effects.get(statToCheck) > 1.0) {
                this.status_effects.replace(statToCheck, 1.0);
            }
        }
    }

    public void clearStatDebuffs() {
        for (String statToCheck : stats) {
            if (this.status_effects.get(statToCheck) < 1.0) {
                this.status_effects.replace(statToCheck, 1.0);
            }
        }
    }

    public boolean hasAilment(String ailment) {
        if (this.status_effects.get(ailment.toLowerCase()) > 0) {
            return true;
        }
        return false;
    }

    public String hasAilment() {
        String[] ailments = {"dazed", "frozen", "shocked"};
        for (String ailmentToCheck : ailments) {
            if (this.status_effects.get(ailmentToCheck) > 0) {
                return ailmentToCheck;
            }
        }
        return "null";
    }

    public void inflictAilment(String ailment) {
        if (!hasAilment(ailment)) {
            this.status_effects.replace(ailment, 2.0);
        }
    }

    public void clearAilment() {
        if (hasAilment("dazed")) {
            this.status_effects.replace("dazed", this.status_effects.get("dazed") - 1);
        } else if (hasAilment("frozen")) {
            this.status_effects.replace("frozen", this.status_effects.get("frozen") - 1);
        } else if (hasAilment("shocked")) {
            this.status_effects.replace("shocked", this.status_effects.get("shocked") - 1);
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

    public boolean isGuarding() {
        if (this.status_effects.get("guarding") == 1.0) {
            return true;
        }
        return false;
    }

    public void guard() {
        this.status_effects.replace("guarding", 1.0);
    }

    public void clearGuard() {
        if (isGuarding()) {
            this.status_effects.replace("guarding", 0.0);
        }
    }

    public void healOverTime() {
        double amount = this.status_effects.get("heal_over_time") % 100;

        if (this.status_effects.get("heal_over_time") > 100) {
            if (checkForSkill("Heal_amp")) {
                increaseHP(amount * 1.5);
            } else if (checkForSkill("Heal_boost")) {
                increaseHP(amount * 1.25);
            } else {
                increaseHP(amount);
            }

            this.status_effects.replace("heal_over_time", this.status_effects.get("heal_over_time") - 100);
        } else if (this.status_effects.get("heal_over_time") > 0) {
            this.status_effects.replace("heal_over_time", 0.0);
        }
    }

    public void addHealOverTime(int amount, int duration) {
        double value = duration * 100 + amount;
        this.status_effects.replace("heal_over_time", value);
    }

    public double getHealOverTime() {
        return this.status_effects.get("heal_over_time");
    }

    public String toString() {
        return
            this.name + ": " + this.hp + "/" + this.max_hp + "HP" + '\n' +
            "Phys attack: " + getStatBooster("phys_attack") + " | Magic attack: " + getStatBooster("magic_attack") + " | Defense: " + getStatBooster("defense") + "\n" +
            "St: " + this.strength + " | Ma: " + this.magic + " | Vi: " + this.vitality + " | Ag: " + this.agility + 
            this.getAffinities();
    }
}
