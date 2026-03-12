package com.howlstudio.scoreboard;

import java.util.UUID;

public class PlayerScore {
    private UUID uuid;
    private String name;
    private int kills;
    private int deaths;
    private long playtimeMs;
    private long joinTime;

    public PlayerScore(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.kills = 0;
        this.deaths = 0;
        this.playtimeMs = 0;
        this.joinTime = System.currentTimeMillis();
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public int getKills() { return kills; }
    public void addKill() { kills++; }
    public int getDeaths() { return deaths; }
    public void addDeath() { deaths++; }
    public double getKD() { return deaths == 0 ? kills : (double) kills / deaths; }
    public long getPlaytimeMs() { return playtimeMs + (System.currentTimeMillis() - joinTime); }
    public void onJoin() { joinTime = System.currentTimeMillis(); }
    public void onLeave() { playtimeMs += System.currentTimeMillis() - joinTime; }
    public String getPlaytimeStr() {
        long mins = getPlaytimeMs() / 60_000;
        return (mins >= 60) ? (mins/60) + "h " + (mins%60) + "m" : mins + "m";
    }
    public int getScore() { return kills * 2 - deaths; }
}
