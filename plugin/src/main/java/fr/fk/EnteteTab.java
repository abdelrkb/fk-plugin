package fr.fk;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.logging.Level;

final class EnteteTab {

    private EnteteTab() {
    }

    static void envoyer(Player joueur, String entete, String pied) {
        try {
            Object paquet = nms("PacketPlayOutPlayerListHeaderFooter").newInstance();
            ecrire(paquet, "a", entete);
            ecrire(paquet, "b", pied);
            Object handle = joueur.getClass().getMethod("getHandle").invoke(joueur);
            Object connexion = handle.getClass().getField("playerConnection").get(handle);
            connexion.getClass().getMethod("sendPacket", nms("Packet")).invoke(connexion, paquet);
        } catch (ReflectiveOperationException e) {
            Bukkit.getLogger().log(Level.WARNING, "[FK] En-tête du tab non envoyé", e);
        }
    }

    private static void ecrire(Object paquet, String champ, String texte) throws ReflectiveOperationException {
        Field field = paquet.getClass().getDeclaredField(champ);
        field.setAccessible(true);
        field.set(paquet, nms("ChatComponentText").getConstructor(String.class).newInstance(texte));
    }

    private static Class<?> nms(String nom) throws ClassNotFoundException {
        String version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        return Class.forName("net.minecraft.server." + version + "." + nom);
    }
}
