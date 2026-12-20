package com.github.silvertreekr.mcprefixachievement.listener;

import com.github.silvertreekr.customItems.models.Reward;
import com.github.silvertreekr.mcprefixachievement.MCPrefixAchievement;
import com.github.silvertreekr.mcprefixachievement.model.PrefixName;
import com.github.silvertreekr.mcprefixachievement.model.PrefixStat;
import com.github.silvertreekr.mcprefixachievement.util.PrefixGranter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityTameEvent;

import java.util.Map;
import java.util.UUID;

public class PlayerTameEventListener extends AbstractPrefixListener {
    private static final Map<Wolf.Variant, PrefixStat> WOLF_VARIANT_STATS = Map.of(
            Wolf.Variant.ASHEN, PrefixStat.TAME_ASHEN_WOLF,
            Wolf.Variant.BLACK, PrefixStat.TAME_BLACK_WOLF,
            Wolf.Variant.CHESTNUT, PrefixStat.TAME_CHESTNUT_WOLF,
            Wolf.Variant.PALE, PrefixStat.TAME_PALE_WOLF,
            Wolf.Variant.RUSTY, PrefixStat.TAME_RUSTY_WOLF,
            Wolf.Variant.SNOWY, PrefixStat.TAME_SNOWY_WOLF,
            Wolf.Variant.SPOTTED, PrefixStat.TAME_SPOTTED_WOLF,
            Wolf.Variant.STRIPED, PrefixStat.TAME_STRIPED_WOLF,
            Wolf.Variant.WOODS, PrefixStat.TAME_WOODS_WOLF
    );
    private final int OWNER_OF_WOLF_REQUIRED_VALUE = plugin.getPrefixConfigManager()
            .getPrefixById(PrefixName.OWNER_OF_WOLF)
            .getRequiredStatValue();

    public PlayerTameEventListener(MCPrefixAchievement plugin) {
        super(plugin);
    }

    @EventHandler
    public void onPlayerTameWolf(EntityTameEvent event) {
        if (!(event.getEntity() instanceof Wolf wolf)) {
            return;
        }
        if (!(event.getOwner() instanceof Player player)) {
            return;
        }
        UUID uuid = player.getUniqueId();

        PrefixStat variantStat = WOLF_VARIANT_STATS.getOrDefault(wolf.getVariant(), PrefixStat.TAME_WOODS_WOLF);
        increaseStatValue(uuid, variantStat);
        if (!(statsManager.getStatValue(uuid, PrefixStat.TAME_ALL_WOLVES) == 0 && hasTamedAllWolves(uuid))) {
            return;
        }

        int count = increaseStatValue(uuid, PrefixStat.TAME_ALL_WOLVES);

        if (count == OWNER_OF_WOLF_REQUIRED_VALUE) {
            player.give(Reward.OWNER_OF_WOLF_REWARD.create(1));
            PrefixGranter.grantPrefix(player, PrefixName.OWNER_OF_WOLF);
            PrefixGranter.broadcastPrefix(player, PrefixName.OWNER_OF_WOLF);
        }
    }

    private boolean hasTamedAllWolves(UUID uuid) {
        for (PrefixStat stat : WOLF_VARIANT_STATS.values()) {
            if (statsManager.getStatValue(uuid, stat) == 0) {
                return false;
            }
        }
        return true;
    }
}
