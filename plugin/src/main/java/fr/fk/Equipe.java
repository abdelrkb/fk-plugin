package fr.fk;

import org.bukkit.ChatColor;

public class Equipe {

    private final String id;
    private final String nom;
    private final ChatColor couleur;

    public Equipe(String id, String nom, ChatColor couleur) {
        this.id = id;
        this.nom = nom;
        this.couleur = couleur;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public ChatColor getCouleur() {
        return couleur;
    }

    public String getNomColore() {
        return couleur + nom;
    }
}
