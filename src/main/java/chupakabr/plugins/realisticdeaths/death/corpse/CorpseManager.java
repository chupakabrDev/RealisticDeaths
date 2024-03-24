package chupakabr.plugins.realisticdeaths.death.corpse;

import lombok.Getter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.api.trait.trait.Inventory;
import net.citizensnpcs.trait.Gravity;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class CorpseManager {
    @Getter
    private static final List<NPC> corpses = new ArrayList<>();

    private CorpseManager() {
        // util
    }

    public static void spawnCorpse(Player player) {
        var npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, player.getName());

        Equipment equipmentTrait = npc.getOrAddTrait(Equipment.class);
        equipmentTrait.set(4, check(player.getInventory().getBoots()));
        equipmentTrait.set(3, check(player.getInventory().getLeggings()));
        equipmentTrait.set(2, check(player.getInventory().getChestplate()));
        equipmentTrait.set(1, check(player.getInventory().getHelmet()));
        equipmentTrait.set(5, check(player.getInventory().getItemInOffHand()));

        npc.getOrAddTrait(Inventory.class).setContents(check(player.getInventory().getContents()));
        npc.getOrAddTrait(Gravity.class).gravitate(false);
        npc.getOrAddTrait(CorpseTrait.class);

        npc.spawn(player.getLocation());
    }

    private static ItemStack check(@Nullable ItemStack item) {
        return item == null || item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE) ? null: item;
    }

    private static ItemStack[] check(@NotNull ItemStack[] items) {
        for (int i = 0; i < items.length; i++) {
            items[i] = check(items[i]);
        }

        return items;
    }
}
