package com.baimo.skillsConditionsMI.config;

import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

/**
 * 声音反馈配置封装
 */
public class SoundConfig {
    private final String namespace;
    private final String key;
    private final float volume;
    private final float pitch;

    public SoundConfig(String namespace, String key, double volume, double pitch) {
        this.namespace = namespace == null ? "minecraft" : namespace;
        this.key = key;
        this.volume = (float) volume;
        this.pitch = (float) pitch;
    }

    public void play(Player player) {
        if (player == null || key == null || key.isEmpty()) return;
        String namespacedKey = namespace + ":" + key;
        try {
            // 尝试使用 Bukkit 提供的枚举快捷方式
            Sound sound = Sound.valueOf(key.toUpperCase());
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (IllegalArgumentException e) {
            // 枚举不存在，使用自定义 namespaced key 播放
            player.playSound(player.getLocation(), namespacedKey, SoundCategory.MASTER, volume, pitch);
        }
    }

    public boolean isEmpty() {
        return key == null || key.trim().isEmpty();
    }
} 