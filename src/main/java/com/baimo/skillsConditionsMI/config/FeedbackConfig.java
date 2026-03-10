package com.baimo.skillsConditionsMI.config;

/**
 * 封装一条技能规则的反馈配置。
 */
public class FeedbackConfig {
    private final String actionbar;
    private final String chat;
    private final TitleConfig title;
    private final SoundConfig sound;

    public FeedbackConfig(String actionbar, String chat, TitleConfig title, SoundConfig sound) {
        this.actionbar = actionbar;
        this.chat = chat;
        this.title = title;
        this.sound = sound;
    }

    public String getActionbar() {
        return actionbar;
    }

    public String getChat() {
        return chat;
    }

    public TitleConfig getTitle() {
        return title;
    }

    public SoundConfig getSound() {
        return sound;
    }

    public boolean isEmpty() {
        return (actionbar == null || actionbar.isEmpty()) &&
               (chat == null || chat.isEmpty()) &&
               (title == null || title.isEmpty()) &&
               (sound == null || sound.isEmpty());
    }
} 