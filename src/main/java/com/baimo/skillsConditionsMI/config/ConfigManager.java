package com.baimo.skillsConditionsMI.config;

import com.baimo.skillsConditionsMI.util.DebugUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

/**
 * 负责加载系统配置与技能规则
 */
public class ConfigManager {

    private final JavaPlugin plugin;
    private SystemConfig systemConfig;
    private Map<String, AbilityRule> ruleMap = new HashMap<>();
    private final DebugUtil debug;

    public ConfigManager(JavaPlugin plugin, DebugUtil debug) {
        this.plugin = plugin;
        this.debug = debug;
    }

    public void load() {
        plugin.saveDefaultConfig();
        loadSystemConfig();
        loadAbilityRules();
    }

    public void reload() {
        plugin.reloadConfig();
        loadSystemConfig();
        loadAbilityRules();
    }

    public SystemConfig getSystemConfig() {
        return systemConfig;
    }

    public AbilityRule matchRule(String skillId, String trigger) {
        if (skillId == null)
            return null;

        // 优先检查全局默认规则 __ALL__，确保对所有技能生效
        AbilityRule globalRule = ruleMap.get("__ALL__");
        if (globalRule != null && globalRule.matchesTrigger(trigger)) {
            return globalRule;
        }

        // 如果没有全局规则或不匹配，再检查具体技能规则
        String id = skillId.toUpperCase();
        AbilityRule specificRule = ruleMap.get(id);
        if (specificRule != null && specificRule.matchesTrigger(trigger)) {
            return specificRule;
        }

        return null;
    }

    /**
     * 分层检查技能限制
     * 1. 先检查全局规则(__ALL__)，如果不通过直接拦截
     * 2. 全局规则通过后，再检查子规则
     * 3. 子规则可以通过ignoreAll选项忽略全局规则
     * 
     * @param skillId 技能ID
     * @param trigger 触发器
     * @param player  玩家对象
     * @return 检查结果
     */
    public RestrictionCheckResult checkRestriction(String skillId, String trigger, org.bukkit.entity.Player player) {
        if (skillId == null)
            return RestrictionCheckResult.allowed();

        String id = skillId.toUpperCase();
        AbilityRule specificRule = ruleMap.get(id);

        // 如果子规则存在且设置了忽略全局规则
        if (specificRule != null && specificRule.isIgnoreAll() && specificRule.matchesTrigger(trigger)) {
            // 只检查子规则，忽略全局规则
            boolean passed = com.baimo.skillsConditionsMI.util.PlaceholderConditionEvaluator.checkAllLines(player,
                    specificRule.getPlaceholders());
            if (!passed) {
                return RestrictionCheckResult.blocked(specificRule, "子规则限制（忽略全局规则）");
            }
            return RestrictionCheckResult.allowed();
        }

        // 检查全局规则
        AbilityRule globalRule = ruleMap.get("__ALL__");
        if (globalRule != null && globalRule.matchesTrigger(trigger)) {
            boolean globalPassed = com.baimo.skillsConditionsMI.util.PlaceholderConditionEvaluator.checkAllLines(player,
                    globalRule.getPlaceholders());
            if (!globalPassed) {
                return RestrictionCheckResult.blocked(globalRule, "全局规则限制");
            }
        }

        // 全局规则通过，检查子规则
        if (specificRule != null && specificRule.matchesTrigger(trigger)) {
            boolean specificPassed = com.baimo.skillsConditionsMI.util.PlaceholderConditionEvaluator
                    .checkAllLines(player, specificRule.getPlaceholders());
            if (!specificPassed) {
                return RestrictionCheckResult.blocked(specificRule, "子规则限制");
            }
        }

        return RestrictionCheckResult.allowed();
    }

    /* ---------------------- 私有加载实现 ---------------------- */

    private void loadSystemConfig() {
        FileConfiguration cfg = plugin.getConfig();
        String folder = cfg.getString("system.restrictions-folder", "abilities");

        DebugUtil.LogLevel lvl = DebugUtil.LogLevel.fromString(cfg.getString("system.debug-level"),
                DebugUtil.LogLevel.INFO);

        this.systemConfig = new SystemConfig(folder, lvl);
        debug.setLevel(lvl);
    }

    private void loadAbilityRules() {
        ruleMap.clear();
        String folderName = systemConfig.getRestrictionsFolder();
        File dir = new File(plugin.getDataFolder(), folderName);
        if (!dir.exists()) {
            // 目录不存在时视为首次启动，创建目录并复制示例配置
            dir.mkdirs();
            plugin.saveResource(folderName + "/skill-restrictions.yml", false);
        }

        // ------------------ 加载目录下的所有 yml 配置 ------------------
        File[] files = dir
                .listFiles((d, name) -> name.toLowerCase().endsWith(".yml") || name.toLowerCase().endsWith(".yaml"));
        if (files != null) {
            for (File file : files) {
                YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
                ConfigurationSection root = yaml.getConfigurationSection("ability-restrictions");
                if (root == null)
                    continue;

                for (String abil : root.getKeys(false)) {
                    // __ALL__ 默认规则由 config.yml 单独配置，这里跳过
                    if ("__ALL__".equalsIgnoreCase(abil))
                        continue;

                    ConfigurationSection sec = root.getConfigurationSection(abil);
                    if (sec == null)
                        continue;

                    List<String> triggers = sec.getStringList("triggers");
                    List<String> placeholders = Collections.emptyList();
                    if (sec.isConfigurationSection("conditions")) {
                        placeholders = sec.getConfigurationSection("conditions").getStringList("placeholders");
                    }
                    boolean ignoreAll = sec.getBoolean("ignoreAll", false);
                    FeedbackConfig fb = parseFeedback(sec.getConfigurationSection("feedback"));
                    AbilityRule rule = new AbilityRule(toUpperList(triggers), placeholders, fb, ignoreAll);
                    ruleMap.put(abil.toUpperCase(), rule);
                }
            }
        }

        // ------------------ 加载 __ALL__ 默认规则（来自 config.yml） ------------------
        ConfigurationSection defSec = plugin.getConfig().getConfigurationSection("default-rule");
        if (defSec != null) {
            List<String> triggers = defSec.getStringList("triggers");
            List<String> placeholders = Collections.emptyList();
            if (defSec.isConfigurationSection("conditions")) {
                placeholders = defSec.getConfigurationSection("conditions").getStringList("placeholders");
            }
            FeedbackConfig fb = parseFeedback(defSec.getConfigurationSection("feedback"));
            AbilityRule rule = new AbilityRule(toUpperList(triggers), placeholders, fb);
            ruleMap.put("__ALL__", rule);
        }

        debug.info("已加载 " + ruleMap.size() + " 条技能规则");
    }

    private List<String> toUpperList(List<String> list) {
        if (list == null)
            return Collections.emptyList();
        List<String> up = new ArrayList<>();
        for (String s : list)
            up.add(s.toUpperCase());
        return up;
    }

    private FeedbackConfig parseFeedback(ConfigurationSection sec) {
        if (sec == null)
            return new FeedbackConfig(null, null, null, null);
        String actb = sec.getString("actionbar");
        String chat = sec.getString("chat");
        TitleConfig title = null;
        if (sec.isConfigurationSection("title")) {
            ConfigurationSection t = sec.getConfigurationSection("title");
            title = new TitleConfig(t.getString("title"), t.getString("subtitle"));
        }
        SoundConfig sound = null;
        if (sec.isConfigurationSection("sound")) {
            ConfigurationSection s = sec.getConfigurationSection("sound");
            sound = new SoundConfig(s.getString("namespace"), s.getString("key"), s.getDouble("volume", 1.0),
                    s.getDouble("pitch", 1.0));
        }
        return new FeedbackConfig(actb, chat, title, sound);
    }
}