package fr.fk;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class Spawn {

    public final String monde;
    public final double x, y, z;
    public final float yaw, pitch;

    public Spawn(String monde, double x, double y, double z, float yaw, float pitch) {
        this.monde = monde;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Spawn(Location location) {
        this(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    public static Spawn lire(ConfigurationSection yaml) {
        return new Spawn(yaml.getString("monde"), yaml.getDouble("x"), yaml.getDouble("y"), yaml.getDouble("z"),
                (float) yaml.getDouble("yaw"), (float) yaml.getDouble("pitch"));
    }

    public void ecrire(ConfigurationSection yaml) {
        yaml.set("monde", monde);
        yaml.set("x", x);
        yaml.set("y", y);
        yaml.set("z", z);
        yaml.set("yaw", yaw);
        yaml.set("pitch", pitch);
    }

    public Location toLocation() {
        World world = Bukkit.getWorld(monde);
        return world == null ? null : new Location(world, x, y, z, yaw, pitch);
    }
}
