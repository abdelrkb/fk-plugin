package fr.fk.ecoute;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import fr.fk.Phase;
import fr.fk.Regles;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class Protections implements Listener {

    private final FallenKingdoms plugin;

    public Protections(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (casseRefusee(event.getPlayer(), event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (poseRefusee(event.getPlayer(), event.getBlock(), event.getBlock().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Material liquide = event.getBucket() == Material.LAVA_BUCKET ? Material.LAVA : Material.WATER;
        if (poseRefusee(event.getPlayer(), event.getBlockClicked().getRelative(event.getBlockFace()), liquide)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (casseRefusee(event.getPlayer(), event.getBlockClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingPlace(HangingPlaceEvent event) {
        Block bloc = event.getBlock().getRelative(event.getBlockFace());
        if (poseRefusee(event.getPlayer(), bloc, Material.ITEM_FRAME)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        Object auteur = event.getRemover();
        if (auteur instanceof Projectile) {
            auteur = ((Projectile) auteur).getShooter();
        }
        if (auteur instanceof Player && casseRefusee((Player) auteur, event.getEntity().getLocation().getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        if (plugin.baseEn(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Player joueur = event.getPlayer();
        boolean marche = event.getAction() == Action.PHYSICAL;
        if (!marche && event.getAction() != Action.RIGHT_CLICK_BLOCK || plugin.ignoreLesRegles(joueur)) {
            return;
        }
        String base = plugin.baseEn(event.getClickedBlock());
        if (Regles.peutInteragir(event.getClickedBlock().getType(), idEquipe(joueur), base)) {
            return;
        }
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.ALLOW);
        if (!marche && !event.isBlockInHand() && estUtilisable(event.getClickedBlock().getType())) {
            plugin.getMessages().envoyer(joueur, "interagir-interdit", "equipe", plugin.nomDeBase(base));
        }
    }

    private boolean estUtilisable(Material material) {
        switch (material) {
            case LEVER:
            case STONE_BUTTON:
            case WOOD_BUTTON:
            case WOODEN_DOOR:
            case SPRUCE_DOOR:
            case BIRCH_DOOR:
            case JUNGLE_DOOR:
            case ACACIA_DOOR:
            case DARK_OAK_DOOR:
            case TRAP_DOOR:
            case FENCE_GATE:
            case SPRUCE_FENCE_GATE:
            case BIRCH_FENCE_GATE:
            case JUNGLE_FENCE_GATE:
            case ACACIA_FENCE_GATE:
            case DARK_OAK_FENCE_GATE:
            case WORKBENCH:
            case FURNACE:
            case BURNING_FURNACE:
            case ANVIL:
            case ENCHANTMENT_TABLE:
            case BREWING_STAND:
            case ENDER_CHEST:
            case HOPPER:
            case DISPENSER:
            case DROPPER:
            case BEACON:
            case BED_BLOCK:
            case DIODE_BLOCK_OFF:
            case DIODE_BLOCK_ON:
            case REDSTONE_COMPARATOR_OFF:
            case REDSTONE_COMPARATOR_ON:
                return true;
            default:
                return false;
        }
    }

    private boolean casseRefusee(Player joueur, Block bloc) {
        String base = plugin.baseEn(bloc);
        if (plugin.ignoreLesRegles(joueur) || Regles.peutCasser(idEquipe(joueur), base)) {
            return false;
        }
        plugin.getMessages().envoyer(joueur, "casser-interdit", "equipe", plugin.nomDeBase(base));
        return true;
    }

    private boolean poseRefusee(Player joueur, Block bloc, Material material) {
        String base = plugin.baseEn(bloc);
        boolean surface = bloc.getWorld().getEnvironment() == World.Environment.NORMAL;
        if (plugin.ignoreLesRegles(joueur)
                || Regles.peutPoser(material, idEquipe(joueur), base, plugin.estActive(Phase.ASSAUT), surface)) {
            return false;
        }
        if (material == Material.TNT) {
            plugin.getMessages().envoyer(joueur, "tnt-interdite", "jour", plugin.getReglages().getJour(Phase.ASSAUT));
        } else if (base == null) {
            plugin.getMessages().envoyer(joueur, "poser-interdit-neutre");
        } else {
            plugin.getMessages().envoyer(joueur, "poser-interdit-base", "equipe", plugin.nomDeBase(base));
        }
        return true;
    }

    private String idEquipe(Player joueur) {
        Equipe equipe = plugin.equipeDe(joueur);
        return equipe == null ? null : equipe.getId();
    }
}
