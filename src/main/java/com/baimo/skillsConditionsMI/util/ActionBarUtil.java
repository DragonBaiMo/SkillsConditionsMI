package com.baimo.skillsConditionsMI.util;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

/**
 * 跨版本发送 ActionBar 消息的工具。
 */
public class ActionBarUtil {
    public static void send(Player player, String message) {
        if (player == null || message == null || message.isEmpty()) return;
        String msg = ColorUtil.translateColors(message);
        try {
            // Spigot 1.20+ 提供 sendActionBar(String) 接口（Paper）
            Player.class.getMethod("sendActionBar", String.class).invoke(player, msg);
        } catch (Exception e) {
            // 退化到旧版 Spigot API
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(msg));
        }
    }
} 