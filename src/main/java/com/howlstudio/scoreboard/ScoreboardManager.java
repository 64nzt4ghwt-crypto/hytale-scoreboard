package com.howlstudio.scoreboard;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.io.*; import java.nio.file.*; import java.util.*;
import java.util.stream.*;

public class ScoreboardManager {
    private final Path dataDir;
    private final Map<UUID, PlayerScore> scores = new LinkedHashMap<>();

    public ScoreboardManager(Path dataDir) {
        this.dataDir = dataDir;
        try { Files.createDirectories(dataDir); } catch (Exception e) {}
        load();
    }

    public void onJoin(UUID uid, String name) {
        scores.computeIfAbsent(uid, id -> new PlayerScore(id, name)).onJoin();
        scores.get(uid).setName(name);
    }

    public void onLeave(UUID uid) {
        if (scores.containsKey(uid)) scores.get(uid).onLeave();
    }

    public PlayerScore getScore(UUID uid) { return scores.get(uid); }

    public List<PlayerScore> getTopByKills(int limit) {
        return scores.values().stream()
            .sorted(Comparator.comparingInt(PlayerScore::getKills).reversed())
            .limit(limit).collect(Collectors.toList());
    }

    public void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (PlayerScore s : scores.values()) {
                sb.append(s.getUuid()).append(",").append(s.getName()).append(",")
                  .append(s.getKills()).append(",").append(s.getDeaths()).append(",")
                  .append(s.getPlaytimeMs()).append("\n");
            }
            Files.writeString(dataDir.resolve("scores.csv"), sb.toString());
        } catch (Exception e) { System.out.println("[Scoreboard] Save error: " + e.getMessage()); }
    }

    private void load() {
        try {
            Path f = dataDir.resolve("scores.csv");
            if (!Files.exists(f)) return;
            for (String line : Files.readAllLines(f)) {
                String[] p = line.split(",");
                if (p.length < 5) continue;
                UUID uid = UUID.fromString(p[0]);
                PlayerScore s = new PlayerScore(uid, p[1]);
                for (int i = 0; i < Integer.parseInt(p[2]); i++) s.addKill();
                for (int i = 0; i < Integer.parseInt(p[3]); i++) s.addDeath();
                scores.put(uid, s);
            }
        } catch (Exception e) { System.out.println("[Scoreboard] Load error: " + e.getMessage()); }
    }

    public AbstractPlayerCommand getScoreboardCommand() {
        return new AbstractPlayerCommand("scoreboard", "View your stats. Usage: /scoreboard") {
            @Override
            protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref, PlayerRef playerRef, World world) {
                UUID uid = playerRef.getUuid();
                PlayerScore s = getScore(uid);
                if (s == null) { playerRef.sendMessage(Message.raw("[Scoreboard] No stats yet.")); return; }
                playerRef.sendMessage(Message.raw("=== Your Stats ==="));
                playerRef.sendMessage(Message.raw("  Kills: " + s.getKills() + "  Deaths: " + s.getDeaths()));
                playerRef.sendMessage(Message.raw("  K/D: " + String.format("%.2f", s.getKD())));
                playerRef.sendMessage(Message.raw("  Playtime: " + s.getPlaytimeStr()));
                playerRef.sendMessage(Message.raw("  Score: " + s.getScore()));
            }
        };
    }

    public AbstractPlayerCommand getTopCommand() {
        return new AbstractPlayerCommand("top", "View top players. Usage: /top") {
            @Override
            protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref, PlayerRef playerRef, World world) {
                List<PlayerScore> top = getTopByKills(10);
                if (top.isEmpty()) { playerRef.sendMessage(Message.raw("[Top] No stats yet.")); return; }
                playerRef.sendMessage(Message.raw("=== Top Players (by kills) ==="));
                for (int i = 0; i < top.size(); i++) {
                    PlayerScore s = top.get(i);
                    playerRef.sendMessage(Message.raw(String.format("  %d. %s — %d kills (K/D: %.2f)",
                        i+1, s.getName(), s.getKills(), s.getKD())));
                }
            }
        };
    }
}
