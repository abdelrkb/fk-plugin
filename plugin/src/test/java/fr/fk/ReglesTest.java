package fr.fk;

import org.bukkit.Material;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReglesTest {

    @Test
    public void casser() {
        assertTrue(Regles.peutCasser("rouge", "rouge"));
        assertTrue(Regles.peutCasser("rouge", null));
        assertTrue(Regles.peutCasser(null, null));
        assertFalse(Regles.peutCasser("rouge", "bleu"));
        assertFalse(Regles.peutCasser(null, "bleu"));
    }

    @Test
    public void poserChezSoi() {
        assertTrue(Regles.peutPoser(Material.DIRT, "rouge", "rouge", false, true));
        assertTrue(Regles.peutPoser(Material.TNT, "rouge", "rouge", false, true));
    }

    @Test
    public void poserChezLEnnemi() {
        assertFalse(Regles.peutPoser(Material.TNT, "rouge", "bleu", false, true));
        assertTrue(Regles.peutPoser(Material.TNT, "rouge", "bleu", true, true));
        assertFalse(Regles.peutPoser(Material.DIRT, "rouge", "bleu", true, true));
        assertFalse(Regles.peutPoser(Material.WATER, "rouge", "bleu", true, true));
    }

    @Test
    public void poserEnTerrainNeutre() {
        assertFalse(Regles.peutPoser(Material.DIRT, "rouge", null, true, true));
        assertFalse(Regles.peutPoser(Material.WATER, "rouge", null, true, true));
        assertFalse(Regles.peutPoser(Material.TNT, "rouge", null, false, true));
        assertTrue(Regles.peutPoser(Material.TNT, "rouge", null, true, true));
    }

    @Test
    public void briquetEtLavePartout() {
        for (String base : new String[]{null, "rouge", "bleu"}) {
            assertTrue(Regles.peutPoser(Material.FIRE, "rouge", base, false, true));
            assertTrue(Regles.peutPoser(Material.LAVA, "rouge", base, false, true));
        }
    }

    @Test
    public void poseLibreDansLeNetherEtLEnd() {
        assertTrue(Regles.peutPoser(Material.COBBLESTONE, "rouge", null, false, false));
        assertTrue(Regles.peutPoser(Material.TNT, "rouge", null, false, false));
        assertFalse(Regles.peutPoser(Material.COBBLESTONE, "rouge", "bleu", false, false));
    }

    @Test
    public void labourerEnTerrainNeutre() {
        assertTrue(Regles.peutPoser(Material.SOIL, "rouge", null, false, true));
        assertFalse(Regles.peutPoser(Material.SOIL, "rouge", "bleu", true, true));
    }

    @Test
    public void interactionsChezLEnnemi() {
        assertTrue(Regles.peutInteragir(Material.CHEST, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.TRAPPED_CHEST, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.TNT, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.WOODEN_DOOR, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.LEVER, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.FURNACE, "rouge", "bleu"));
    }

    @Test
    public void litEtLabourEnnemis() {
        assertFalse(Regles.peutInteragir(Material.BED_BLOCK, "rouge", "bleu"));
        assertFalse(Regles.peutInteragir(Material.SOIL, "rouge", "bleu"));
        assertTrue(Regles.peutInteragir(Material.BED_BLOCK, "rouge", "rouge"));
        assertTrue(Regles.peutInteragir(Material.BED_BLOCK, "rouge", null));
    }
}
