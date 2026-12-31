package fr.fk;

import org.bukkit.configuration.ConfigurationSection;

public class Zone {

    public final String monde;
    public final int minX, minZ;
    public final int maxX, maxZ;

    public Zone(String monde, int x1, int z1, int x2, int z2) {
        this.monde = monde;
        minX = Math.min(x1, x2);
        minZ = Math.min(z1, z2);
        maxX = Math.max(x1, x2);
        maxZ = Math.max(z1, z2);
    }

    public static Zone lire(ConfigurationSection yaml) {
        return new Zone(yaml.getString("monde"),
                yaml.getInt("min.x"), yaml.getInt("min.z"),
                yaml.getInt("max.x"), yaml.getInt("max.z"));
    }

    public void ecrire(ConfigurationSection yaml) {
        yaml.set("monde", monde);
        yaml.set("min.x", minX);
        yaml.set("min.z", minZ);
        yaml.set("max.x", maxX);
        yaml.set("max.z", maxZ);
    }

    public boolean contient(String monde, int x, int z) {
        return this.monde.equals(monde)
                && x >= minX && x <= maxX
                && z >= minZ && z <= maxZ;
    }

    public boolean chevauche(Zone autre) {
        return monde.equals(autre.monde)
                && minX <= autre.maxX && maxX >= autre.minX
                && minZ <= autre.maxZ && maxZ >= autre.minZ;
    }

    @Override
    public String toString() {
        return "x " + minX + " à " + maxX + ", z " + minZ + " à " + maxZ + " (" + monde + ")";
    }
}
