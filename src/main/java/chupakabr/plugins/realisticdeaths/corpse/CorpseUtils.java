package chupakabr.plugins.realisticdeaths.corpse;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import lombok.experimental.UtilityClass;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings("UnstableApiUsage")
@UtilityClass
public class CorpseUtils {

    @NotNull
    public String serialize(ItemStack... items) {
        return Arrays.stream(items)
                .filter(Objects::nonNull)
                .map(ItemStack::serializeAsBytes)
                .map(Base64.getEncoder()::encodeToString)
                .collect(Collectors.joining(";"));
    }

    @NotNull
    public ItemStack[] deserialize(String str) {
        if (str.trim().isEmpty())
            return new ItemStack[0];

        return Arrays.stream(str.split(";"))
                .filter(s -> !s.trim().isEmpty())
                .map(Base64.getDecoder()::decode)
                .map(ItemStack::deserializeBytes)
                .toArray(ItemStack[]::new);
    }

    public ResolvableProfile getSkinProfile(Player p) {
        return ResolvableProfile.resolvableProfile(p.getPlayerProfile());
    }

    public ItemStack check(@Nullable ItemStack item) {
        return item == null || item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE) ? null : item;
    }

    public ItemStack[] check(ItemStack @NotNull [] items) {
        for (int i = 0; i < items.length; i++) {
            items[i] = check(items[i]);
        }

        return items;
    }
}
