package com.howlstudio.scoreboard;

import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

/**
 * ScoreboardPlugin — Live server scoreboard with configurable stats display.
 *
 * Features:
 *   - Player count display
 *   - Server TPS display
 *   - Individual player stats (kills, deaths, playtime)
 *   - /scoreboard command
 *   - Configurable display format
 */
public final class ScoreboardPlugin extends JavaPlugin {
    private ScoreboardManager manager;
    public ScoreboardPlugin(JavaPluginInit init) { super(init); }

    @Override
    protected void setup() {
        System.out.println("[Scoreboard] Loading...");
        manager = new ScoreboardManager(getDataDirectory());
        new ScoreboardListener(manager).register();
        CommandManager cmd = CommandManager.get();
        cmd.register(manager.getScoreboardCommand());
        cmd.register(manager.getTopCommand());
        System.out.println("[Scoreboard] Ready.");
    }

    @Override
    protected void shutdown() {
        if (manager != null) manager.save();
        System.out.println("[Scoreboard] Stopped.");
    }
}
