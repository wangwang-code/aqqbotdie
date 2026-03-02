package wangwng34.aqqbotdie;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;

public final class Aqqbotdie extends JavaPlugin {

    private static Aqqbotdie instance;
    private String qqGroup;
    private boolean debugMode;

    @Override
    public void onEnable() {
        instance = this;

        // 检查AQQBot依赖
        if (!getServer().getPluginManager().isPluginEnabled("AQQBot")) {
            getLogger().severe("AQQBot 没有安装/启用！插件将被禁用！");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // 初始化配置文件
        if (!initConfig()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // 注册事件监听器
        getServer().getPluginManager().registerEvents(new DeathEventListener(), this);

        getLogger().info("死亡通知插件已启用 - QQ群: " + qqGroup);
    }

    @Override
    public void onDisable() {
        getLogger().info("死亡通知插件已禁用");
    }

    /**
     * 初始化配置文件
     * @return true 配置有效，false 配置无效需禁用插件
     */
    private boolean initConfig() {
        // 保存默认配置
        saveDefaultConfig();

        // 重新加载配置
        reloadConfig();
        FileConfiguration config = getConfig();

        // 读取配置
        qqGroup = config.getString("qq-group", "");
        debugMode = config.getBoolean("debug", false);

        // 检查是否是首次运行（配置文件刚被释放）
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            getLogger().info("首次运行，已创建配置文件。请修改config.yml后重启服务器");
            return false;
        }

        // 检查群号配置
        if (qqGroup == null || qqGroup.isEmpty() || qqGroup.equals("-1")) {
            getLogger().severe("配置文件中的qq-group未设置或为-1，插件将被禁用！");
            return false;
        }

        return true;
    }

    @Override
    public void saveDefaultConfig() {
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            getDataFolder().mkdirs();
            saveResource("config.yml", false);
        }
    }

    // Getter方法
    public static Aqqbotdie getInstance() {
        return instance;
    }

    public String getQqGroup() {
        return qqGroup;
    }

    public boolean isDebugMode() {
        return debugMode;
    }
}