package com.baimo.skillsConditionsMI.config;

/**
 * 技能限制检查结果
 */
public class RestrictionCheckResult {
    private final boolean blocked; // 是否被拦截
    private final AbilityRule rule; // 用于反馈的规则（可能是全局规则或子规则）
    private final String reason; // 拦截原因（用于调试）

    public RestrictionCheckResult(boolean blocked, AbilityRule rule, String reason) {
        this.blocked = blocked;
        this.rule = rule;
        this.reason = reason;
    }

    /**
     * 创建未被拦截的结果
     */
    public static RestrictionCheckResult allowed() {
        return new RestrictionCheckResult(false, null, "允许执行");
    }

    /**
     * 创建被拦截的结果
     */
    public static RestrictionCheckResult blocked(AbilityRule rule, String reason) {
        return new RestrictionCheckResult(true, rule, reason);
    }

    public boolean isBlocked() {
        return blocked;
    }

    public AbilityRule getRule() {
        return rule;
    }

    public String getReason() {
        return reason;
    }
}