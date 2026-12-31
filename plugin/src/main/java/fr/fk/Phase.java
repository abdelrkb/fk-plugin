package fr.fk;

public enum Phase {

    PVP("PvP"),
    NETHER("Nether"),
    ASSAUT("Assaut"),
    END("End");

    private final String nom;

    Phase(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public String getCle() {
        return name().toLowerCase();
    }
}
