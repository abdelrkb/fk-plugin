package fr.fk.ecoute;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import fr.fk.Partie;
import fr.fk.Phase;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Portails implements Listener {

    private final FallenKingdoms plugin;
    private final Map<UUID, Long> derniersMessages = new HashMap<>();

    public Portails(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEnter(EntityPortalEnterEvent event) {
        if (!(event.getEntity() instanceof Player)
                || event.getLocation().getWorld().getEnvironment() != World.Environment.NORMAL) {
            return;
        }
        Player joueur = (Player) event.getEntity();
        Material portail = event.getLocation().getBlock().getType();
        Phase phase = portail == Material.PORTAL ? Phase.NETHER : Phase.END;
        if (!estFermee(phase, joueur)) {
            return;
        }
        Vector recul = joueur.getLocation().getDirection().setY(0).normalize().multiply(-0.6).setY(0.3);
        joueur.setVelocity(recul);
        prevenir(joueur, phase);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        if (event.getFrom().getWorld().getEnvironment() != World.Environment.NORMAL) {
            return;
        }
        Phase phase = event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL ? Phase.END : Phase.NETHER;
        if (estFermee(phase, event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        derniersMessages.remove(event.getPlayer().getUniqueId());
    }

    public void expulser() {
        if (plugin.getPartie().getEtat() == Partie.Etat.ATTENTE) {
            return;
        }
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            World.Environment dimension = joueur.getWorld().getEnvironment();
            if (dimension == World.Environment.NORMAL || joueur.isDead()) {
                continue;
            }
            Phase phase = dimension == World.Environment.NETHER ? Phase.NETHER : Phase.END;
            if (estFermee(phase, joueur)) {
                joueur.leaveVehicle();
                joueur.teleport(retour(joueur));
                prevenir(joueur, phase);
            }
        }
    }

    private Location retour(Player joueur) {
        Equipe equipe = plugin.equipeDe(joueur);
        Location spawn = equipe == null ? null : plugin.getDeroulement().spawnDe(equipe.getId());
        return spawn == null ? plugin.getDeroulement().monde().getSpawnLocation() : spawn;
    }

    private boolean estFermee(Phase phase, Player joueur) {
        return !plugin.estActive(phase) && !plugin.ignoreLesRegles(joueur);
    }

    private void prevenir(Player joueur, Phase phase) {
        long maintenant = System.currentTimeMillis();
        Long dernier = derniersMessages.get(joueur.getUniqueId());
        if (dernier != null && maintenant - dernier < 2000) {
            return;
        }
        derniersMessages.put(joueur.getUniqueId(), maintenant);
        plugin.getMessages().envoyer(joueur, "dimension-fermee",
                "phase", phase.getNom(), "jour", plugin.getReglages().getJour(phase));
    }
}
