package fr.fk;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TableauTest {

    private final Reglages reglages = new Reglages(YamlConfiguration.loadConfiguration(new InputStreamReader(
            getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8)));

    @Test
    public void enCours() {
        String texte = texte(Partie.Etat.EN_COURS, 5, "bleu");
        assertTrue(texte, texte.contains("Jour : 5"));
        assertTrue(texte, texte.contains("Équipe : Bleu"));
        assertTrue(texte, texte.contains("Phase : Nether"));
        assertTrue(texte, texte.contains("Assaut (jour 6)"));
    }

    @Test
    public void sansEquipeNiPhase() {
        String texte = texte(Partie.Etat.EN_COURS, 1, null);
        assertTrue(texte, texte.contains("Équipe : aucune"));
        assertTrue(texte, texte.contains("Phase : Préparation"));
    }

    @Test
    public void attenteEtPause() {
        assertTrue(texte(Partie.Etat.ATTENTE, 1, null).contains("En attente"));
        assertTrue(texte(Partie.Etat.PAUSE, 4, null).contains("Pause"));
    }

    @Test
    public void dernierePhase() {
        assertTrue(texte(Partie.Etat.EN_COURS, 9, null).contains("Prochain : aucun"));
    }

    @Test
    public void lignesUniquesEtAssezCourtes() {
        for (Partie.Etat etat : Partie.Etat.values()) {
            for (int jour = 1; jour < 10; jour++) {
                List<String> lignes = Tableau.lignes(reglages, etat, jour, reglages.getEquipe("jaune"));
                assertEquals(lignes.size(), new HashSet<>(lignes).size());
                for (String ligne : lignes) {
                    assertTrue(ligne, ligne.length() <= 40);
                }
            }
        }
    }

    private String texte(Partie.Etat etat, int jour, String equipe) {
        return ChatColor.stripColor(String.join("\n", Tableau.lignes(reglages, etat, jour, reglages.getEquipe(equipe))));
    }
}
