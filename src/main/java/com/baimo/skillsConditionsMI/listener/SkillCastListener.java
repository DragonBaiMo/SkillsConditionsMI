package com.baimo.skillsConditionsMI.listener;

import com.baimo.skillsConditionsMI.config.AbilityRule;
import com.baimo.skillsConditionsMI.config.ConfigManager;
import com.baimo.skillsConditionsMI.feedback.FeedbackDispatcher;
import com.baimo.skillsConditionsMI.util.DebugUtil;
import com.baimo.skillsConditionsMI.util.PlaceholderConditionEvaluator;
import io.lumine.mythic.lib.api.event.skill.PlayerCastSkillEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * 监听 MythicLib 的 PlayerSkillCastEvent，并根据规则做拦截
 */
public class SkillCastListener implements Listener {

    private final ConfigManager cfg;
    private final FeedbackDispatcher dispatcher;
    private final DebugUtil log;

    public SkillCastListener(ConfigManager cfg, FeedbackDispatcher dispatcher, DebugUtil log) {
        this.cfg = cfg;
        this.dispatcher = dispatcher;
        this.log = log;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSkillCast(PlayerCastSkillEvent event) {
        // 根据技术文档的调用链：event -> getCast() -> getHandler() -> getId()
        // 直接从 cast 对象获取 handler，再取技能 ID
        String skillId = event.getCast().getHandler().getId().toUpperCase();
        String trigger = event.getCast().getTrigger().toString().toUpperCase();
        
        // 直接使用事件自身提供的玩家对象
        org.bukkit.entity.Player player = event.getPlayer();

        // 使用新的分层检查方法
        com.baimo.skillsConditionsMI.config.RestrictionCheckResult result = cfg.checkRestriction(skillId, trigger, player);
        
        if (result.isBlocked()) {
            // 先取消事件，阻止技能执行
            event.setCancelled(true);
            
            // 然后发送自定义反馈（如果有配置的话）
            dispatcher.dispatch(player, result.getRule());
            
            log.debug("技能 " + skillId + " 被拦截，触发方式=" + trigger + "，原因=" + result.getReason());
        }
    }
} 