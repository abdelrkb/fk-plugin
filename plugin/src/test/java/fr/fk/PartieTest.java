package fr.fk;

import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PartieTest {

    @Rule
    public TemporaryFolder dossier = new TemporaryFolder();

    private File fichier;
    private Partie partie;
    private final UUID joueur = UUID.randomUUID();

    @Before
    public void preparer() {
        fichier = new File(dossier.getRoot(), "partie.yml");
        partie = new Partie(fichier);
    }

    @Test
    public void toutEstRelu() throws Exception {
        partie.affecter(joueur, "rouge");
        partie.setZone("rouge", new Zone("world", 0, 0, 10, 10));
        partie.setSpawn("rouge", new Spawn("world", 5.5, 61, 5.5, 90, 10));
        partie.setEtat(Partie.Etat.EN_COURS);
        partie.setJour(4);
        partie.sauvegarder();

        Partie relue = new Partie(fichier);
        relue.charger();
        assertEquals(Partie.Etat.EN_COURS, relue.getEtat());
        assertEquals(4, relue.getJour());
        assertEquals("rouge", relue.equipeDe(joueur));
        assertEquals("x 0 à 10, z 0 à 10 (world)", relue.getZone("rouge").toString());
        Spawn spawn = relue.getSpawn("rouge");
        assertEquals("world", spawn.monde);
        assertEquals(5.5, spawn.x, 0);
        assertEquals(61, spawn.y, 0);
        assertEquals(90, spawn.yaw, 0);
        assertEquals(10, spawn.pitch, 0);
    }

    @Test
    public void ancienFichierSansEquipes() throws Exception {
        Files.write(fichier.toPath(), "etat: ATTENTE\njour: 1\n".getBytes());
        partie.charger();
        assertNull(partie.equipeDe(joueur));
        assertNull(partie.getZone("rouge"));
    }

    @Test(expected = InvalidConfigurationException.class)
    public void etatInconnuRefuse() throws Exception {
        Files.write(fichier.toPath(), "etat: FINI\n".getBytes());
        partie.charger();
    }

    @Test
    public void remiseAZeroDesAbsentsEstGardee() throws Exception {
        partie.marquerARemettreAZero(joueur);
        partie.sauvegarder();

        Partie relue = new Partie(fichier);
        relue.charger();
        assertTrue(relue.consommerRemiseAZero(joueur));
        assertFalse(relue.consommerRemiseAZero(joueur));
    }

    @Test
    public void unJoueurNAQuUneEquipe() {
        partie.affecter(joueur, "rouge");
        partie.affecter(joueur, "bleu");
        assertEquals("bleu", partie.equipeDe(joueur));
        assertTrue(partie.membres("rouge").isEmpty());
        partie.retirer(joueur);
        assertNull(partie.equipeDe(joueur));
    }

    @Test
    public void baseALaPosition() {
        partie.setZone("rouge", new Zone("world", 0, 0, 10, 10));
        partie.setZone("bleu", new Zone("world", 20, 0, 30, 10));
        assertEquals("rouge", partie.baseEn("world", 10, 10));
        assertEquals("bleu", partie.baseEn("world", 20, 10));
        assertNull(partie.baseEn("world", 15, 10));
    }

    @Test
    public void chevauchementIgnoreSaPropreBase() {
        partie.setZone("rouge", new Zone("world", 0, 0, 10, 10));
        Zone agrandie = new Zone("world", 0, 0, 15, 15);
        assertNull(partie.baseChevauchee("rouge", agrandie));
        assertEquals("rouge", partie.baseChevauchee("bleu", agrandie));
    }
}
