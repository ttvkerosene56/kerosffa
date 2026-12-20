package com.keros.ffa.altar;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CooldownManager {
    private static final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<UUID, Map<String, Long>>();
    private static final Map<UUID, Map<String, Long>> durations = new ConcurrentHashMap<UUID, Map<String, Long>>();
    public static final Map<String, String> displayNames = new ConcurrentHashMap<String, String>();
    private static final Map<UUID, Map<String, Long>> cooldownStarts = new ConcurrentHashMap<UUID, Map<String, Long>>();
    private static final Map<UUID, Map<String, Long>> durationStarts = new ConcurrentHashMap<UUID, Map<String, Long>>();
    private static final Map<UUID, Long> activeCharges = new ConcurrentHashMap<UUID, Long>();
    private static final Map<UUID, Long> chargeMaxTimes = new ConcurrentHashMap<UUID, Long>();

    public static void setDuration(UUID playerUUID, String key, long seconds) {
        durations.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap()).put(key, System.currentTimeMillis() + seconds * 1000L);
        durationStarts.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap()).put(key, System.currentTimeMillis());
    }

    public static boolean isEffectActive(UUID playerUUID, String key) {
        return CooldownManager.getEffectTimeLeft(playerUUID, key) > 0L;
    }

    public static long getEffectTimeLeft(UUID playerUUID, String key) {
        Map<String, Long> playerDurations = durations.get(playerUUID);
        if (playerDurations != null && playerDurations.containsKey(key)) {
            long timeLeft = playerDurations.get(key) - System.currentTimeMillis();
            return timeLeft > 0L ? timeLeft : 0L;
        }
        return 0L;
    }

    public static void clearSpecificDuration(UUID playerUUID, String key) {
        Map<String, Long> playerDurations = durations.get(playerUUID);
        if (playerDurations != null) {
            playerDurations.remove(key);
        }
    }

    public static void cleanupExpiredDurations() {
        long currentTime = System.currentTimeMillis();
        for (UUID playerUUID : durations.keySet()) {
            Map<String, Long> playerDurations = durations.get(playerUUID);
            if (playerDurations == null) continue;
            playerDurations.entrySet().removeIf(entry -> (Long)entry.getValue() <= currentTime);
        }
    }

    public static boolean isOnCooldown(UUID playerUUID, String key) {
        return CooldownManager.getCooldownTimeLeft(playerUUID, key) > 0L;
    }

    public static Map<String, Long> getPlayerCooldowns(UUID uuid) {
        return cooldowns.getOrDefault(uuid, Map.of());
    }

    public static Map<String, Long> getPlayerDurations(UUID uuid) {
        return durations.getOrDefault(uuid, Map.of());
    }

    public static long getCooldownStart(UUID uuid, String key) {
        return cooldownStarts.getOrDefault(uuid, Map.of()).getOrDefault(key, 0L);
    }

    public static long getDurationStart(UUID uuid, String key) {
        return durationStarts.getOrDefault(uuid, Map.of()).getOrDefault(key, 0L);
    }

    public static void setCooldown(UUID playerUUID, String key, long seconds) {
        cooldowns.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap()).put(key, System.currentTimeMillis() + seconds * 1000L);
        cooldownStarts.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap()).put(key, System.currentTimeMillis());
    }

    public static long getCooldownTimeLeft(UUID playerUUID, String key) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        if (playerCooldowns != null && playerCooldowns.containsKey(key)) {
            long timeLeft = playerCooldowns.get(key) - System.currentTimeMillis();
            return timeLeft > 0L ? timeLeft : 0L;
        }
        return 0L;
    }

    public static void clearSpecificCooldown(UUID playerUUID, String key) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        if (playerCooldowns != null) {
            playerCooldowns.remove(key);
        }
    }

    public static void cleanupAllExpiredCooldowns() {
        long currentTime = System.currentTimeMillis();
        for (UUID playerUUID : cooldowns.keySet()) {
            Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
            if (playerCooldowns == null) continue;
            playerCooldowns.entrySet().removeIf(entry -> (Long)entry.getValue() <= currentTime);
        }
    }

    public static void removeAllCooldowns(UUID playerUUID) {
        cooldowns.remove(playerUUID);
    }

    public static void startCharge(UUID playerUUID, long maxChargeTime) {
        activeCharges.put(playerUUID, System.currentTimeMillis());
        chargeMaxTimes.put(playerUUID, maxChargeTime * 1000L);
    }

    public static void cancelCharge(UUID playerUUID) {
        activeCharges.remove(playerUUID);
        chargeMaxTimes.remove(playerUUID);
    }

    public static boolean isCharging(UUID playerUUID) {
        return activeCharges.containsKey(playerUUID);
    }

    public static double getChargeProgress(UUID playerUUID) {
        if (!CooldownManager.isCharging(playerUUID)) {
            return 0.0;
        }
        long startTime = activeCharges.get(playerUUID);
        long maxTime = chargeMaxTimes.getOrDefault(playerUUID, 7000L);
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.min((double)elapsed / (double)maxTime, 1.0);
    }

    public static double releaseCharge(UUID playerUUID) {
        double progress = CooldownManager.getChargeProgress(playerUUID);
        CooldownManager.cancelCharge(playerUUID);
        return progress;
    }
}

