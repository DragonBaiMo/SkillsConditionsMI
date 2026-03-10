package com.baimo.skillsConditionsMI.config;

import java.util.Collections;
import java.util.List;

/**
 * 单个技能规则模型
 * 
 * 支持的触发器配置方式：
 * - 具体触发器列表：[RIGHT_CLICK, ATTACK]
 * - 所有触发器：[ALL]
 * - 空列表：[] （默认匹配所有触发器）
 */
public class AbilityRule {
    private final List<String> triggers; // 触发方式列表，大写
    private final List<String> placeholders; // 占位符表达式
    private final FeedbackConfig feedback;
    private final boolean ignoreAll; // 是否忽略全局规则，默认false

    public AbilityRule(List<String> triggers, List<String> placeholders, FeedbackConfig feedback) {
        this(triggers, placeholders, feedback, false);
    }

    public AbilityRule(List<String> triggers, List<String> placeholders, FeedbackConfig feedback, boolean ignoreAll) {
        this.triggers = triggers == null ? Collections.emptyList() : triggers;
        this.placeholders = placeholders == null ? Collections.emptyList() : placeholders;
        this.feedback = feedback;
        this.ignoreAll = ignoreAll;
    }

    /**
     * 检查指定触发器是否匹配当前规则
     * 
     * @param trigger 触发器名称（如 RIGHT_CLICK, ATTACK 等）
     * @return 如果匹配则返回 true，否则返回 false
     */
    public boolean matchesTrigger(String trigger) {
        // 如果触发器列表为空，匹配所有触发器
        if (triggers.isEmpty())
            return true;

        // 如果包含 ALL，匹配所有触发器
        if (triggers.contains("ALL"))
            return true;

        // 检查是否包含指定的触发器
        return triggers.contains(trigger.toUpperCase());
    }

    public List<String> getPlaceholders() {
        return placeholders;
    }

    public FeedbackConfig getFeedback() {
        return feedback;
    }

    public boolean isIgnoreAll() {
        return ignoreAll;
    }
}