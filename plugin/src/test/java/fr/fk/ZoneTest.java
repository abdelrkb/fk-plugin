package fr.fk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ZoneTest {

    private final Zone zone = new Zone("world", 10, -5, 0, 5);

    @Test
    public void coinsInclus() {
        assertTrue(zone.contient("world", 0, -5));
        assertTrue(zone.contient("world", 10, 5));
    }

    @Test
    public void horsZone() {
        assertFalse(zone.contient("world", 11, 0));
        assertFalse(zone.contient("world", 5, 6));
        assertFalse(zone.contient("world_nether", 5, 0));
    }

    @Test
    public void chevauchement() {
        assertTrue(zone.chevauche(new Zone("world", 10, 5, 20, 20)));
        assertFalse(zone.chevauche(new Zone("world", 11, -5, 20, 5)));
        assertFalse(zone.chevauche(new Zone("world", 0, 6, 10, 15)));
        assertFalse(zone.chevauche(new Zone("autre", 0, -5, 10, 5)));
    }

    @Test
    public void description() {
        assertEquals("x 0 à 10, z -5 à 5 (world)", zone.toString());
    }
}
