package com.baimo.skillsConditionsMI.feedback;

import com.baimo.skillsConditionsMI.config.AbilityRule;
import com.baimo.skillsConditionsMI.config.FeedbackConfig;
import com.baimo.skillsConditionsMI.util.ActionBarUtil;
import com.baimo.skillsConditionsMI.util.ColorUtil;
import com.baimo.skillsConditionsMI.util.DebugUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * 根据规则或系统默认配置发送反馈
 */
public class FeedbackDispatcher {

    private final DebugUtil log;

    public FeedbackDispatcher(DebugUtil log) {
        this.log = log;
    }

    public void dispatch(Player player, AbilityRule rule) {
        FeedbackConfig f = rule.getFeedback();
        // 只有明确配置了feedback才发送，否则不显示任何警告
        if (f != null && !f.isEmpty()) {
            log.debug("发送自定义反馈给玩家: " + player.getName());
            send(player, f);
        } else {
            log.debug("规则没有配置反馈，静默拦截技能: " + player.getName());
        }
    }

    private void send(Player p, FeedbackConfig f) {
        // actionbar
        if (f.getActionbar() != null) {
            ActionBarUtil.send(p, PlaceholderAPI.setPlaceholders(p, f.getActionbar()));
        }
        // chat
        if (f.getChat() != null) {
            p.sendMessage(ColorUtil.translateColors(PlaceholderAPI.setPlaceholders(p, f.getChat())));
        }
        // title
        if (f.getTitle() != null && !f.getTitle().isEmpty()) {
            f.getTitle().send(p);
        }
        // sound
        if (f.getSound() != null && !f.getSound().isEmpty()) {
            f.getSound().play(p);
        }
    }


} 