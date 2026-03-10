package com.baimo.skillsConditionsMI.config;

import com.baimo.skillsConditionsMI.util.ColorUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * 封装 Title 类型反馈配置。
 */
public class TitleConfig {
    private final String title;
    private final String subtitle;

    public TitleConfig(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    /**
     * 向玩家发送 Title。
     */
    public void send(Player player) {
        if (player == null) return;
        String t = ColorUtil.translateColors(PlaceholderAPI.setPlaceholders(player, title != null ? title : ""));
        String sub = ColorUtil.translateColors(PlaceholderAPI.setPlaceholders(player, subtitle != null ? subtitle : ""));
        // 10,60,10 tick 动画参数可根据需求调整
        player.sendTitle(t, sub, 10, 60, 10);
    }

    public boolean isEmpty() {
        return (title == null || title.isEmpty()) && (subtitle == null || subtitle.isEmpty());
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }
} 