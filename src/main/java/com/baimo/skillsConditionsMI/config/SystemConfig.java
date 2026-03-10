package com.baimo.skillsConditionsMI.config;

import com.baimo.skillsConditionsMI.util.DebugUtil;

/**
 * SystemConfig 封装 plugins/SkillsConditionsMI/config.yml 的系统级配置。
 */
public class SystemConfig {

    private final String restrictionsFolder;
    private final DebugUtil.LogLevel debugLevel;

    public SystemConfig(String restrictionsFolder, DebugUtil.LogLevel debugLevel) {
        this.restrictionsFolder = restrictionsFolder;
        this.debugLevel = debugLevel;
    }

    public String getRestrictionsFolder() {
        return restrictionsFolder;
    }

    public DebugUtil.LogLevel getDebugLevel() {
        return debugLevel;
    }
} 