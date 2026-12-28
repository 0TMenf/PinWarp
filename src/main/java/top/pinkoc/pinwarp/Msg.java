package top.pinkoc.pinwarp;

import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/** 消息渲染：支持传统 & 色号 与 MiniMessage 格式（config.yml: minimessage.enable） */
public final class Msg {
    private static MiniMessage mini = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
        .hexColors()
        .useUnusualXRepeatedCharacterHexFormat()
        .build();
    private static BukkitAudiences audiences;

    private Msg() {
    }

    public static void init(PinWarp plugin) {
        audiences = BukkitAudiences.create(plugin);
    }

    public static void shutdown() {
        if (audiences != null) {
            audiences.close();
            audiences = null;
        }
    }

    public static boolean miniMessageEnabled(PinWarp plugin) {
        return plugin.getConfig().getBoolean("minimessage.enable", false);
    }

    /** 解析 MiniMessage 字符串为 Component */
    public static Component parse(String raw) {
        return mini.deserialize(raw == null ? "" : raw);
    }

    /** 渲染为带 § 色号的字符串（用于 GUI 标题/物品名等不支持 Component 的 API） */
    public static String render(PinWarp plugin, String raw) {
        if (raw == null) {
            return "";
        }
        if (miniMessageEnabled(plugin)) {
            try {
                return LEGACY.serialize(parse(raw));
            } catch (Throwable var3) {
                return ChatColor.translateAlternateColorCodes('&', raw);
            }
        } else {
            return ChatColor.translateAlternateColorCodes('&', raw);
        }
    }

    /** 发送聊天消息（MiniMessage 开启时以 Component 发送，支持 RGB 渐变） */
    public static void send(PinWarp plugin, CommandSender var1, String raw) {
        if (miniMessageEnabled(plugin) && audiences != null) {
            try {
                audiences.sender(var1).sendMessage(parse(raw));
                return;
            } catch (Throwable ignored) {
            }
        }
        var1.sendMessage(ChatColor.translateAlternateColorCodes('&', raw == null ? "" : raw));
    }
}
