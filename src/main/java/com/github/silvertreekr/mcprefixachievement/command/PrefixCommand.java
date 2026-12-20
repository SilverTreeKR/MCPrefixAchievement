package com.github.silvertreekr.mcprefixachievement.command;

import com.github.silvertreekr.mcprefixachievement.MCPrefixAchievement;
import com.github.silvertreekr.mcprefixachievement.config.PrefixConfigManager;
import com.github.silvertreekr.mcprefixachievement.model.Prefix;
import com.github.silvertreekr.mcprefixachievement.model.PrefixName;
import com.github.silvertreekr.mcprefixachievement.util.PrefixGranter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class PrefixCommand extends BukkitCommand {
    public PrefixCommand(@NotNull JavaPlugin plugin) {
        super("칭호");
        setAliases(List.of("cldgh", "prefix"));
        plugin.getServer().getCommandMap().register("mcprefixachievement", this);
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String @NotNull [] args) {
        // /칭호 목록 [페이지] -> 칭호들의 목록을 보는 커맨드 (15개씩 끊어서 페이지)
        // /칭호 지급 [대상 플레이어] [칭호ID] -> 대상 플레이어에게 칭호를 지급하는 커맨드
        // /칭호 -> 칭호 명령어들 반환
        if (args.length == 0) {
            if (sender instanceof Player player) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0f, 1.0f);
            }
            sender.sendRichMessage("<bold>【 칭호 】 <reset>사용 가능한 명령어:");
            sender.sendRichMessage("<bold>【 칭호 】 <reset>/칭호 목록 [페이지] - 칭호들의 목록을 확인합니다.");
            sender.sendRichMessage("<bold>【 칭호 】 <reset>/[칭호명] - 특정 칭호의 특수 효과를 부여받습니다.");
            sender.sendRichMessage("<bold>【 칭호 】 <reset>(공백 없이 입력)");
            if (!sender.isOp()) {
                return true;
            }
            sender.sendRichMessage("<bold>【 칭호 】 ");
            sender.sendRichMessage("<bold>【 칭호 】 <reset>/칭호 지급 [대상 플레이어] [칭호ID] ");
            sender.sendRichMessage("<bold>【 칭호 】 <reset>- 대상 플레이어에게 칭호를 지급합니다.");
            return true;
        }

        PrefixConfigManager prefixConfigManager = MCPrefixAchievement.getInstance().getPrefixConfigManager();
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "목록", "list" -> {
                SortedMap<Integer, Prefix> prefixMap = prefixConfigManager.getPrefixMap();
                if (args.length == 1) {
                    int index = 1;
                    for (Map.Entry<Integer, Prefix> entry : prefixMap.entrySet()) {
                        if (index > 10) break;
                        PrefixName prefixName = PrefixName.getPrefixByIndex(entry.getKey());
                        sendPrefixListLine(sender, entry.getKey(), entry.getValue(), prefixName);
                        index++;
                    }
                    return true;
                }
                if (args.length == 2) {
                    try {
                        int page = Integer.parseInt(args[1]);
                        if (page < 1) {
                            sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바르지 않은 페이지 번호입니다.");
                            if (!(sender instanceof Player player)) {
                                return false;
                            }
                            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                            return false;
                        }
                        int pageSize = 10;
                        int skip = (page - 1) * pageSize;
                        if (skip >= prefixMap.size()) {
                            sender.sendRichMessage("<bold>【 칭호 】 <reset><red>해당 페이지에는 칭호가 존재하지 않습니다.");
                            if (!(sender instanceof Player player)) {
                                return false;
                            }
                            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                            return false;
                        }
                        int shown = 0;
                        for (Map.Entry<Integer, Prefix> entry : prefixMap.entrySet()) {
                            if (shown >= skip) {
                                PrefixName prefixName = PrefixName.getPrefixByIndex(entry.getKey());
                                sendPrefixListLine(sender, entry.getKey(), entry.getValue(), prefixName);
                            }
                            shown++;
                            if (shown >= skip + pageSize) break;
                        }
                        return true;
                    } catch (NumberFormatException e) {
                        sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바르지 않은 페이지 번호입니다.");
                        if (!(sender instanceof Player player)) {
                            return false;
                        }
                        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                        return false;
                    }
                }
            }
            case "지급", "give" -> {
                if (!sender.isOp()) {
                    sender.sendRichMessage("<bold>【 칭호 】 <reset><red>이 명령어를 사용할 권한이 없습니다.");
                    if (!(sender instanceof Player player)) {
                        return false;
                    }
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                    return false;
                }

                if (args.length < 3) {
                    sender.sendRichMessage("<bold>【 칭호 】 <reset>사용법: /칭호 지급 [대상 플레이어] [칭호ID]");
                    if (!(sender instanceof Player player)) {
                        return false;
                    }
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                    return false;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendRichMessage("<bold>【 칭호 】 <reset><red>온라인 상태인 플레이어가 아닙니다.");
                    if (!(sender instanceof Player player)) {
                        return false;
                    }
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                    return false;
                }
                try {
                    PrefixName prefixName = PrefixName.getPrefixByIndex(Integer.parseInt(args[2]));
                    Prefix prefix = prefixConfigManager.getPrefixById(prefixName);

                    if (prefix == null) {
                        sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바르지 않은 칭호 ID입니다.");
                        if (sender instanceof Player player) {
                            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                        }
                        return false;
                    }

                    PrefixGranter.grantPrefix(target, prefixName);
                    sender.sendRichMessage(
                            "<bold>【 칭호 】 <reset><aqua><target><reset>님께 <prefix> 칭호를 지급했습니다.",
                            Placeholder.component("target", Component.text(target.getName())),
                            Placeholder.component("prefix", prefix.getDisplayPrefix())
                    );
                    if (!(sender instanceof Player player)) {
                        return true;
                    }
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                    return true;

                } catch (NumberFormatException e) {
                    sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바르지 않은 칭호 ID입니다.");
                    if (!(sender instanceof Player player)) {
                        return false;
                    }
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                    return false;
                }
            }
            default -> {
                sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바르지 않은 사용법입니다.");
                sender.sendRichMessage("<bold>【 칭호 】 <reset><red>올바른 사용법: /칭호 정보 [칭호명] 또는 /칭호 목록 [페이지]");
                if (!(sender instanceof Player player)) {
                    return false;
                }
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
                return false;
            }
        }
        return false;
    }

    private void sendPrefixListLine(CommandSender sender, int id, Prefix prefix, PrefixName prefixName) {
        Component hoverText = Component.text("")
                .append(prefix.getDisplayPrefix())
                .appendNewline()
                .append(Component.text("달성 조건: "))
                .append(prefix.getDescription())
                .appendNewline()
                .append(Component.text("달성 보상: "))
                .append(prefix.getReward());

        if (sender instanceof Player player) {
            boolean hasPrefix = MCPrefixAchievement.getInstance().getUserPrefixManager().hasPrefix(player.getUniqueId(), prefixName);
            hoverText = hoverText.appendNewline().appendNewline();
            if (hasPrefix) {
                hoverText = hoverText.append(MiniMessage.miniMessage().deserialize("현재 이 칭호를 <bold><green>보유<reset>하고 있습니다."));
            } else {
                hoverText = hoverText.append(MiniMessage.miniMessage().deserialize("현재 이 칭호를 <bold><red>미보유<reset>하고 있습니다."));
            }
        }

        Component line = Component.text("【 칭호 】 ")
                .decorate(TextDecoration.BOLD)
                .append(Component.text(id + ". ").decoration(TextDecoration.BOLD, false))
                .append(prefix.getDisplayPrefix())
                .hoverEvent(HoverEvent.showText(hoverText));

        sender.sendMessage(line);
    }
    // /칭호 정보 [칭호ID] -> 특정 칭호의 달성 조건을 보는 커맨드
    // /칭호 목록 [페이지] -> 칭호들의 목록을 보는 커맨드 (15개씩 끊어서 페이지)
    // /칭호 지급 [대상 플레이어] [칭호ID] -> 대상 플레이어에게 칭호를 지급하는 커맨드
    @Override
    public @NotNull List<String> tabComplete(@NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
            List<String> completions = new ArrayList<>();
            if ("목록".startsWith(input)) {
                completions.add("목록");
            }
            if ("list".startsWith(input)) {
                completions.add("list");
            }
            if ("지급".startsWith(input) && sender.isOp()) {
                completions.add("지급");
            }
            if ("give".startsWith(input) && sender.isOp()) {
                completions.add("give");
            }
            return completions;
        }
        if (args.length == 2) {
            if (args[0].equals("목록") || (args[0].equalsIgnoreCase("list"))) {
                return List.of("[페이지]");
            }
            if ((args[0].equals("지급") || args[0].equalsIgnoreCase("give")) && sender.isOp()) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase()
                                .startsWith(args[1].toLowerCase()))
                        .toList();
            }
        }
        if (args.length == 3) {
            if ((args[0].equals("지급") || args[0].equalsIgnoreCase("give")) && sender.isOp()) {
                return List.of("[칭호ID]");
            }
        }
        return Collections.emptyList();
    }
}