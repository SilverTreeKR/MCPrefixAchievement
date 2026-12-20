package com.github.silvertreekr.mcprefixachievement.listener;

import com.github.silvertreekr.customItems.models.Reward;
import com.github.silvertreekr.mcprefixachievement.MCPrefixAchievement;
import com.github.silvertreekr.mcprefixachievement.dao.UserPrefixManager;
import com.github.silvertreekr.mcprefixachievement.model.PrefixName;
import com.github.silvertreekr.mcprefixachievement.model.PrefixStat;
import com.github.silvertreekr.mcprefixachievement.util.PrefixGranter;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class PlayerFishEventListener extends AbstractPrefixListener {
    private static final Set<Material> FISHES = EnumSet.of(
            Material.COD,
            Material.SALMON,
            Material.PUFFERFISH,
            Material.TROPICAL_FISH
    );
    private final int NEWBIE_FISHERMAN_REQUIRED_VALUE = plugin.getPrefixConfigManager()
            .getPrefixById(PrefixName.NEWBIE_FISHERMAN)
            .getRequiredStatValue();
    private final int FISHERMAN_REQUIRED_VALUE = plugin.getPrefixConfigManager()
            .getPrefixById(PrefixName.FISHERMAN)
            .getRequiredStatValue();
    private final int PRO_FISHERMAN_REQUIRED_VALUE = plugin.getPrefixConfigManager()
            .getPrefixById(PrefixName.PRO_FISHERMAN)
            .getRequiredStatValue();
    private final int FRIEND_OF_SEA_REQUIRED_VALUE = plugin.getPrefixConfigManager()
            .getPrefixById(PrefixName.FRIEND_OF_SEA)
            .getRequiredStatValue();

    public PlayerFishEventListener(MCPrefixAchievement plugin) {
        super(plugin);
    }

    // FISHING - 플레이어가 낚싯대를 캐스팅할 때
    // BITE - 낚시 바늘에 물고기가 걸렸을 때
    // CAUGHT_ENTITY - 플레이어가 물고기가 아닌 엔티티를 낚았을 때
    //                 ex) 사람, 몬스터 등
    // CAUGHT_FISH - 플레이어가 물고기를 낚았을 때 (쓰레기 포함)
    // IN_GROUND - 찌가 땅에 처박혔을 때
    // REEL_IN - 플레이어가 입질이 없을 때 캐스팅 했을 때
    // FAILED_ATTEMPT - 플레이어가 입질이 왔는데 제때 물고기를 낚지 못했을 때
    // LURED - 물고기가 찌로 헤엄치기 시작할 때

    @EventHandler
    public void onPlayerCaughtFish(PlayerFishEvent event) {

        // 플레이어가 물고기를 낚았을 때만
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }
        if (!(event.getCaught() instanceof Item caughtItem)) {
            return;
        }

        ItemStack stack = caughtItem.getItemStack();
        Material type = stack.getType();
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        UserPrefixManager prefixManager = plugin.getUserPrefixManager();

        // 물고기가 아닌 경우
        if (!FISHES.contains(type)) {
            return;
        }

        int count = increaseStatValue(uuid, PrefixStat.CAUGHT_ANY_FISH);

        // 초보 낚시꾼
        if (count >= NEWBIE_FISHERMAN_REQUIRED_VALUE && !prefixManager.hasPrefix(uuid, PrefixName.NEWBIE_FISHERMAN)) {
            player.give(Reward.NEWBIE_FISHERMAN_REWARD.create(1));
            PrefixGranter.grantPrefix(player, PrefixName.NEWBIE_FISHERMAN);
        }

        // 어부
        if (count >= FISHERMAN_REQUIRED_VALUE && !prefixManager.hasPrefix(uuid, PrefixName.FISHERMAN)) {
            player.give(Reward.FISHERMAN_REWARD.create(32));
            PrefixGranter.grantPrefix(player, PrefixName.FISHERMAN);
        }

        // 강태공
        if (count >= PRO_FISHERMAN_REQUIRED_VALUE && !prefixManager.hasPrefix(uuid, PrefixName.PRO_FISHERMAN)) {
            player.give(Reward.FISHERMAN_REWARD.create(64));
            player.give(Reward.PRO_FISHERMAN_REWARD.create(64));
            PrefixGranter.grantPrefix(player, PrefixName.PRO_FISHERMAN);
            PrefixGranter.broadcastPrefix(player, PrefixName.PRO_FISHERMAN);
        }

        // 바다의 친구
        if (count >= FRIEND_OF_SEA_REQUIRED_VALUE && !prefixManager.hasPrefix(uuid, PrefixName.FRIEND_OF_SEA)) {
            PrefixGranter.grantPrefix(player, PrefixName.FRIEND_OF_SEA);
            PrefixGranter.broadcastPrefix(player, PrefixName.FRIEND_OF_SEA);
        }
    }
}