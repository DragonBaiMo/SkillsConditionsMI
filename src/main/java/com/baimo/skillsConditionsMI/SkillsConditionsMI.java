package com.baimo.skillsConditionsMI;

import com.baimo.skillsConditionsMI.config.ConfigManager;
import com.baimo.skillsConditionsMI.feedback.FeedbackDispatcher;
import com.baimo.skillsConditionsMI.listener.SkillCastListener;
import com.baimo.skillsConditionsMI.util.DebugUtil;
import com.baimo.skillsConditionsMI.util.PlaceholderConditionEvaluator;
import com.baimo.skillsConditionsMI.util.PlaceholderUtil;
import org.bukkit.plugin.java.JavaPlugin;

public final class SkillsConditionsMI extends JavaPlugin {

    @Override
    public void onEnable() {
        // 初始化调试器，默认 INFO 级别，稍后根据配置调整
        this.debug = new DebugUtil(this, DebugUtil.LogLevel.INFO);

        // 初始化 Placeholder 工具 & 条件解析器
        PlaceholderUtil.initialize(this);
        PlaceholderConditionEvaluator.init(this);

        // 加载配置
        this.configManager = new ConfigManager(this, debug);
        configManager.load();

        // 根据配置更新日志级别
        debug.setLevel(configManager.getSystemConfig().getDebugLevel());

        // 初始化反馈调度器并注册监听
        FeedbackDispatcher dispatcher = new FeedbackDispatcher(debug);
        getServer().getPluginManager().registerEvents(
                new SkillCastListener(configManager, dispatcher, debug), this);

        debug.info("SkillsConditionsMI 已启用，版本 " + getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        debug.info("SkillsConditionsMI 已关闭。");
    }

    /* -------------------------------- 命令处理 -------------------------------- */
    @Override
    public boolean onCommand(org.bukkit.command.CommandSender sender,
                             org.bukkit.command.Command command,
                             String label,
                             String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("skillsconditionsmi.reload")) {
                sender.sendMessage("§c你没有权限执行此命令。");
                return true;
            }
            long start = System.currentTimeMillis();
            configManager.reload();
            debug.setLevel(configManager.getSystemConfig().getDebugLevel());
            sender.sendMessage("§a[SkillsConditionsMI] 配置已重载，用时 " + (System.currentTimeMillis() - start) + "ms");
            return true;
        }
        sender.sendMessage("§e用法: /" + label + " reload");
        return true;
    }

    // -------------------------------- 字段 --------------------------------
    private DebugUtil debug;
    private ConfigManager configManager;
}
