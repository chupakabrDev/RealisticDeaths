package chupakabr.plugins.realisticdeaths.death.corpse;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.data.Config;
import dev.geco.gsit.api.GSitAPI;
import lombok.val;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.persistence.Persist;
import net.citizensnpcs.api.trait.Trait;
import net.citizensnpcs.api.trait.TraitName;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.api.trait.trait.Inventory;
import net.citizensnpcs.api.util.DataKey;
import net.citizensnpcs.trait.EntityPoseTrait;
import net.citizensnpcs.util.PlayerAnimation;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

@TraitName("corpse")
public class CorpseTrait extends Trait {
    @Persist("realisticcorpse.corpse")
    private long timer = Config.getLong("corpse.lifetime");

    public CorpseTrait() {
        super("corpse");
    }

    public void update() {
        var inventory = getInventoryTrait().getContents();
        var equipment = getEquipmentTrait().getEquipment();

        if (Stream.concat(Arrays.stream(inventory), Arrays.stream(equipment)).allMatch(Objects::isNull)) {
            npc.destroy();
        }
    }

    private Inventory getInventoryTrait() {
        return npc.getOrAddTrait(Inventory.class);
    }

    private Equipment getEquipmentTrait() {
        return npc.getOrAddTrait(Equipment.class);
    }

    @Override
    public void onSpawn() {
        CorpseManager.get().getCorpses().add(npc);
        var player = (Player) npc.getEntity();
        if (RealisticDeaths.isGSitEnabled()) GSitAPI.setCanPlayerSit(player, false);
    }

    @Override
    public void save(DataKey key) {
        key.setLong("timer", timer);
    }

    @Override
    public void load(DataKey key) {
        this.timer = key.getLong("timer");

        var player = (Player) npc.getEntity();
        if (RealisticDeaths.isGSitEnabled()) GSitAPI.setCanPlayerSit(player, false);
    }

    @EventHandler
    public void NPCClick(NPCRightClickEvent event) {
        val player = event.getClicker();

        if (player.isSneaking()) {
            var equipment = event.getNPC().getOrAddTrait(Equipment.class);

            for (int i = 1; i <= 5; i++) {
                if (equipment.get(i) == null) continue;
                var inv = player.getInventory();
                var item = equipment.get(i);

                if (Arrays.stream(inv.getStorageContents()).noneMatch(Objects::isNull)) {
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                } else inv.addItem(item);

                equipment.set(i, null);
                break;
            }

            update();
        } else {
            event.getNPC().getOrAddTrait(Inventory.class).openInventory(player);
        }
    }

    @Override
    public void run() {
        val player = (Player) npc.getEntity();
        if (player == null) return;
        val location = player.getLocation();
        val block = location.getBlock();
        val blockType = block.getType();

//        if (blockType.equals(Material.AIR)) {
//            GSitAPI.startCrawl(player);
//            PlayerAnimation.SLEEP.play(player);
//        } else GSitAPI.createPose(block, player, Pose.SWIMMING);

        if (timer <= 0) {
            val inventory = getInventoryTrait().getContents();
            val equipment = getEquipmentTrait().getEquipment();

            equipment[0] = null;

            val a = Arrays.stream(inventory).filter(Objects::nonNull);
            val b = Arrays.stream(equipment).filter(Objects::nonNull);
            val items = Stream.concat(a, b).toList();

            items.forEach(item -> player.getWorld().dropItemNaturally(location, item));

            CorpseManager.get().getCorpses().remove(npc);

            this.npc.destroy();
        } else {
            timer--;
        }
    }

}
