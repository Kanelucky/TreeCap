package org.kanelucky.treecap;

import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.yaml.snakeyaml.YamlSnakeYamlConfigurer;
import lombok.Getter;
import org.allaymc.api.plugin.Plugin;
import org.allaymc.api.server.Server;
import org.kanelucky.treecap.listener.BlockBreakListener;
import org.kanelucky.treecap.manager.TreeCapConfig;

import java.io.File;
import java.io.IOException;

public class TreeCap extends Plugin {

    private static TreeCap instance;

    @Getter
    private TreeCapConfig config;

    public TreeCap() {
        instance = this;
    }

    @Override
    public void onEnable() {
        File dataFolder = getPluginContainer().dataFolder()
                                              .toFile();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        this.config = loadConfig(dataFolder);
        Server.getInstance()
              .getEventBus()
              .registerListener(new BlockBreakListener());

    }

    @Override
    public void onDisable() {
        this.config.save();
    }

    private TreeCapConfig loadConfig(File dataFolder) {
        File file = new File(dataFolder, "config.yml");

        if (file.getParentFile() != null && !file.getParentFile()
                                                 .exists()) {
            file.getParentFile()
                .mkdirs();
        }

        return ConfigManager.create(TreeCapConfig.class, it -> {
            it.withConfigurer(new YamlSnakeYamlConfigurer());
            it.withBindFile(file);
            it.saveDefaults();
            it.load(true);
        });
    }

    public static TreeCap getInstance() {
        return instance;
    }
}
