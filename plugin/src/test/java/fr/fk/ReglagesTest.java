package fr.fk;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ReglagesTest {

    private YamlConfiguration config;
    private Reglages reglages;

    @Before
    public void charger() {
        config = YamlConfiguration.loadConfiguration(new InputStreamReader(
                getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        reglages = new Reglages(config);
    }

    @Test
    public void quatreEquipes() {
        assertEquals(Arrays.asList("rouge", "bleu", "vert", "jaune"), new ArrayList<>(reglages.getEquipes().keySet()));
        assertEquals(ChatColor.RED, reglages.getEquipe("rouge").getCouleur());
        assertEquals("Rouge", reglages.getEquipe("ROUGE").getNom());
        assertNull(reglages.getEquipe("rose"));
        assertNull(reglages.getEquipe(null));
    }

    @Test
    public void chaquePhaseCommenceASonJour() {
        int[] jours = {3, 5, 6, 8};
        for (int i = 0; i < jours.length; i++) {
            Phase phase = Phase.values()[i];
            assertFalse(phase.name(), reglages.estActive(phase, jours[i] - 1));
            assertTrue(phase.name(), reglages.estActive(phase, jours[i]));
            assertTrue(phase.name(), reglages.estActive(phase, jours[i] + 1));
        }
    }

    @Test
    public void phaseCourante() {
        assertNull(reglages.phaseCourante(2));
        assertEquals(Phase.PVP, reglages.phaseCourante(4));
        assertEquals(Phase.ASSAUT, reglages.phaseCourante(7));
        assertEquals(Phase.END, reglages.phaseCourante(20));
    }

    @Test
    public void prochainePhase() {
        assertEquals(Phase.PVP, reglages.prochainePhase(1));
        assertEquals(Phase.NETHER, reglages.prochainePhase(3));
        assertNull(reglages.prochainePhase(8));
    }

    @Test
    public void phasesDebloqueesEntreDeuxJours() {
        assertEquals(Collections.singletonList(Phase.PVP), reglages.phasesDebloquees(2, 3));
        assertEquals(Arrays.asList(Phase.PVP, Phase.NETHER, Phase.ASSAUT), reglages.phasesDebloquees(1, 7));
        assertTrue(reglages.phasesDebloquees(3, 4).isEmpty());
        assertTrue(reglages.phasesDebloquees(6, 2).isEmpty());
    }

    @Test
    public void ordreDesPhasesSelonLaConfig() {
        config.set("jours.end", 2);
        Reglages modifie = new Reglages(config);
        assertEquals(Phase.END, modifie.prochainePhase(1));
        assertEquals(Phase.END, modifie.phaseCourante(2));
    }

    @Test
    public void protectionPlafonneeSelonLaMatiere() {
        assertEquals(3, plafond(Material.IRON_CHESTPLATE, Enchantment.PROTECTION_ENVIRONMENTAL, 4));
        assertEquals(2, plafond(Material.DIAMOND_BOOTS, Enchantment.PROTECTION_ENVIRONMENTAL, 3));
        assertEquals(1, plafond(Material.DIAMOND_BOOTS, Enchantment.PROTECTION_ENVIRONMENTAL, 1));
        assertEquals(4, plafond(Material.GOLD_HELMET, Enchantment.PROTECTION_ENVIRONMENTAL, 4));
    }

    @Test
    public void tranchantPlafonneSelonLaMatiere() {
        assertEquals(4, plafond(Material.IRON_SWORD, Enchantment.DAMAGE_ALL, 5));
        assertEquals(3, plafond(Material.DIAMOND_SWORD, Enchantment.DAMAGE_ALL, 4));
        assertEquals(3, plafond(Material.DIAMOND_AXE, Enchantment.DAMAGE_ALL, 5));
    }

    @Test
    public void livresPlafonnesAuMaximumPossible() {
        assertEquals(3, plafond(Material.BOOK, Enchantment.PROTECTION_ENVIRONMENTAL, 4));
        assertEquals(4, plafond(Material.ENCHANTED_BOOK, Enchantment.DAMAGE_ALL, 5));
    }

    @Test
    public void fireAspectRetirePartout() {
        for (Material material : new Material[]{Material.IRON_SWORD, Material.GOLD_SWORD, Material.WOOD_SWORD, Material.ENCHANTED_BOOK}) {
            Map<Enchantment, Integer> enchantements = Collections.singletonMap(Enchantment.FIRE_ASPECT, 1);
            assertTrue(material.name(), reglages.plafonner(enchantements, material).isEmpty());
        }
    }

    @Test
    public void autresEnchantementsIntacts() {
        Map<Enchantment, Integer> enchantements = new HashMap<>();
        enchantements.put(Enchantment.DURABILITY, 3);
        enchantements.put(Enchantment.PROTECTION_FIRE, 4);
        assertEquals(enchantements, reglages.plafonner(enchantements, Material.DIAMOND_CHESTPLATE));
    }

    @Test
    public void seuleSpeedUnEstAutorisee() {
        assertTrue(reglages.potionAutorisee("SPEED", 1));
        assertFalse(reglages.potionAutorisee("SPEED", 2));
        assertFalse(reglages.potionAutorisee("INCREASE_DAMAGE", 1));
        assertFalse(reglages.potionAutorisee("HEAL", 1));
    }

    @Test
    public void ingredientsDeBrassage() {
        assertTrue(reglages.ingredientAutorise(Material.NETHER_STALK));
        assertTrue(reglages.ingredientAutorise(Material.SUGAR));
        assertFalse(reglages.ingredientAutorise(Material.GLOWSTONE_DUST));
        assertFalse(reglages.ingredientAutorise(Material.BLAZE_POWDER));
        assertFalse(reglages.ingredientAutorise(Material.FERMENTED_SPIDER_EYE));
    }

    @Test
    public void ancienneConfigSansEquipesUtiliseLesValeursParDefaut() {
        YamlConfiguration ancienne = new YamlConfiguration();
        ancienne.set("jours.pvp", 4);
        ancienne.setDefaults(config);
        Reglages complete = new Reglages(ancienne);
        assertEquals(4, complete.getEquipes().size());
        assertEquals(4, complete.getJour(Phase.PVP));
        assertEquals(5, complete.getJour(Phase.NETHER));
        assertTrue(complete.ingredientAutorise(Material.SUGAR));
        assertTrue(complete.potionAutorisee("SPEED", 1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void couleurInconnueRefusee() {
        config.set("equipes.rouge.couleur", "ROUGE");
        new Reglages(config);
    }

    @Test(expected = IllegalArgumentException.class)
    public void jourInvalideRefuse() {
        config.set("jours.nether", "cinq");
        new Reglages(config);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ingredientInconnuRefuse() {
        config.set("potions.ingredients", Collections.singletonList("SUCRE"));
        new Reglages(config);
    }

    private int plafond(Material material, Enchantment enchantement, int niveau) {
        return reglages.plafonner(Collections.singletonMap(enchantement, niveau), material).get(enchantement);
    }
}
