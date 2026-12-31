package fr.fk;

import org.bukkit.Material;

public final class Regles {

    private Regles() {
    }

    public static boolean peutCasser(String equipe, String base) {
        return base == null || base.equals(equipe);
    }

    public static boolean peutPoser(Material material, String equipe, String base, boolean assaut, boolean surface) {
        if (material == Material.FIRE || material == Material.LAVA) {
            return true;
        }
        if (base == null) {
            return !surface || material == Material.SOIL || material == Material.TNT && assaut;
        }
        return base.equals(equipe) || material == Material.TNT && assaut;
    }

    public static boolean peutInteragir(Material bloc, String equipe, String base) {
        return peutCasser(equipe, base)
                || bloc == Material.CHEST
                || bloc == Material.TRAPPED_CHEST
                || bloc == Material.TNT;
    }
}
