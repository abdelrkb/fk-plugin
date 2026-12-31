package fr.fk;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Reglages {

    private final Configuration config;
    private final Map<String, Equipe> equipes = new LinkedHashMap<>();
    private final Map<Phase, Integer> jours = new EnumMap<>(Phase.class);
    private final Map<String, Integer> potions = new HashMap<>();
    private final Set<Material> ingredients = EnumSet.noneOf(Material.class);
    private final int protectionFer;
    private final int protectionDiamant;
    private final int tranchantFer;
    private final int tranchantDiamant;
    private final int fireAspect;
    private final boolean pommeDeNotch;

    public Reglages(Configuration config) {
        this.config = config;

        ConfigurationSection sectionEquipes = section("equipes");
        for (String id : sectionEquipes.getKeys(false)) {
            String couleur = sectionEquipes.getString(id + ".couleur", "");
            equipes.put(id.toLowerCase(Locale.ROOT), new Equipe(id.toLowerCase(Locale.ROOT),
                    sectionEquipes.getString(id + ".nom", id), ChatColor.valueOf(couleur)));
        }
        for (Phase phase : Phase.values()) {
            jours.put(phase, entier("jours." + phase.getCle(), 1));
        }
        ConfigurationSection sectionPotions = section("potions.autorisees");
        for (String type : sectionPotions.getKeys(false)) {
            potions.put(type.toUpperCase(Locale.ROOT), sectionPotions.getInt(type));
        }
        for (String nom : config.getStringList("potions.ingredients")) {
            ingredients.add(Material.valueOf(nom));
        }
        protectionFer = entier("enchantements.protection.fer", 0);
        protectionDiamant = entier("enchantements.protection.diamant", 0);
        tranchantFer = entier("enchantements.tranchant.fer", 0);
        tranchantDiamant = entier("enchantements.tranchant.diamant", 0);
        fireAspect = entier("enchantements.fire-aspect", 0);
        pommeDeNotch = config.getBoolean("pomme-de-notch");
    }

    private ConfigurationSection section(String chemin) {
        if (config.isSet(chemin)) {
            ConfigurationSection section = config.getConfigurationSection(chemin);
            if (section == null) {
                throw new IllegalArgumentException(chemin + " est vide ou mal écrit");
            }
            return section;
        }
        return config.getDefaults().getConfigurationSection(chemin);
    }

    private int entier(String chemin, int minimum) {
        Object valeur = config.get(chemin);
        if (!(valeur instanceof Integer) || (Integer) valeur < minimum) {
            throw new IllegalArgumentException(chemin + " : nombre entier attendu, " + minimum + " ou plus");
        }
        return (Integer) valeur;
    }

    public Map<String, Equipe> getEquipes() {
        return equipes;
    }

    public Equipe getEquipe(String id) {
        return id == null ? null : equipes.get(id.toLowerCase(Locale.ROOT));
    }

    public int getJour(Phase phase) {
        return jours.get(phase);
    }

    public boolean estActive(Phase phase, int jour) {
        return jour >= getJour(phase);
    }

    public Phase phaseCourante(int jour) {
        Phase courante = null;
        for (Phase phase : Phase.values()) {
            if (estActive(phase, jour) && (courante == null || getJour(phase) >= getJour(courante))) {
                courante = phase;
            }
        }
        return courante;
    }

    public Phase prochainePhase(int jour) {
        Phase prochaine = null;
        for (Phase phase : Phase.values()) {
            if (!estActive(phase, jour) && (prochaine == null || getJour(phase) < getJour(prochaine))) {
                prochaine = phase;
            }
        }
        return prochaine;
    }

    public List<Phase> phasesDebloquees(int ancienJour, int nouveauJour) {
        List<Phase> phases = new ArrayList<>();
        for (Phase phase : Phase.values()) {
            if (!estActive(phase, ancienJour) && estActive(phase, nouveauJour)) {
                phases.add(phase);
            }
        }
        return phases;
    }

    public Map<Enchantment, Integer> plafonner(Map<Enchantment, Integer> enchantements, Material material) {
        Map<Enchantment, Integer> resultat = new HashMap<>();
        for (Map.Entry<Enchantment, Integer> entree : enchantements.entrySet()) {
            int niveau = Math.min(entree.getValue(), niveauMax(entree.getKey(), material));
            if (niveau > 0) {
                resultat.put(entree.getKey(), niveau);
            }
        }
        return resultat;
    }

    private int niveauMax(Enchantment enchantement, Material material) {
        if (enchantement.equals(Enchantment.FIRE_ASPECT)) {
            return fireAspect;
        }
        if (enchantement.equals(Enchantment.PROTECTION_ENVIRONMENTAL)) {
            return selonMatiere(material, protectionFer, protectionDiamant);
        }
        if (enchantement.equals(Enchantment.DAMAGE_ALL)) {
            return selonMatiere(material, tranchantFer, tranchantDiamant);
        }
        return Integer.MAX_VALUE;
    }

    private int selonMatiere(Material material, int fer, int diamant) {
        if (material == Material.BOOK || material == Material.ENCHANTED_BOOK) {
            return Math.max(fer, diamant);
        }
        if (material.name().startsWith("IRON_")) {
            return fer;
        }
        return material.name().startsWith("DIAMOND_") ? diamant : Integer.MAX_VALUE;
    }

    public boolean potionAutorisee(String type, int niveau) {
        return niveau <= potions.getOrDefault(type, 0);
    }

    public boolean ingredientAutorise(Material material) {
        return ingredients.contains(material);
    }

    public boolean pommeDeNotchAutorisee() {
        return pommeDeNotch;
    }
}
