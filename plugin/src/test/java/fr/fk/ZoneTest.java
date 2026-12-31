package fr.fk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ZoneTest {

    private final Zone zone = new Zone("world", 10, 70, -5, 0, 60, 5);

    @Test
    public void coinsInclus() {
        assertTrue(zone.contient("world", 0, 60, -5));
        assertTrue(zone.contient("world", 10, 70, 5));
    }

    @Test
    public void horsZone() {
        assertFalse(zone.contient("world", 11, 65, 0));
        assertFalse(zone.contient("world", 5, 59, 0));
        assertFalse(zone.contient("world", 5, 71, 0));
        assertFalse(zone.contient("world", 5, 65, 6));
        assertFalse(zone.contient("world_nether", 5, 65, 0));
    }

    @Test
    public void chevauchement() {
        assertTrue(zone.chevauche(new Zone("world", 10, 70, 5, 20, 80, 20)));
        assertFalse(zone.chevauche(new Zone("world", 11, 60, -5, 20, 70, 5)));
        assertFalse(zone.chevauche(new Zone("world", 0, 71, -5, 10, 80, 5)));
        assertFalse(zone.chevauche(new Zone("autre", 0, 60, -5, 10, 70, 5)));
    }

    @Test
    public void description() {
        assertEquals("0 60 -5 -> 10 70 5 (world)", zone.toString());
    }
}
