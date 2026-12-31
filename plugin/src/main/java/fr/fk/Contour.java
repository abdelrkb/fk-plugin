package fr.fk;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class Contour {

    private static final int DISTANCE = 48;

    private Contour() {
    }

    public static void montrer(Plugin plugin, Player joueur, Zone zone) {
        new BukkitRunnable() {
            private int restant = 20;

            @Override
            public void run() {
                if (restant-- == 0 || !joueur.isOnline()) {
                    cancel();
                } else if (joueur.getWorld().getName().equals(zone.monde)) {
                    dessiner(joueur, zone);
                }
            }
        }.runTaskTimer(plugin, 0, 10);
    }

    private static void dessiner(Player joueur, Zone zone) {
        int[] xs = {zone.minX, zone.maxX + 1};
        int sol = joueur.getLocation().getBlockY();
        int[] ys = {sol, sol + 4};
        int[] zs = {zone.minZ, zone.maxZ + 1};
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                for (int x = xs[0]; x <= xs[1]; x++) {
                    point(joueur, x, ys[i], zs[j]);
                }
                for (int y = sol - 10; y <= sol + 20; y++) {
                    point(joueur, xs[i], y, zs[j]);
                }
                for (int z = zs[0]; z <= zs[1]; z++) {
                    point(joueur, xs[i], ys[j], z);
                }
            }
        }
    }

    private static void point(Player joueur, int x, int y, int z) {
        Location point = new Location(joueur.getWorld(), x, y, z);
        if (point.distanceSquared(joueur.getLocation()) < DISTANCE * DISTANCE) {
            joueur.spigot().playEffect(point, Effect.FLAME, 0, 0, 0, 0, 0, 0, 1, DISTANCE);
        }
    }
}
