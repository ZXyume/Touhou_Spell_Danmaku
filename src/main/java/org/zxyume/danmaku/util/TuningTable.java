package org.zxyume.danmaku.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;

/**
 * 数值表加载器（P4）：从 jar 内 {@code assets/touhou_spell_danmaku/ammo_stats.json} 读取
 * 冷却矩阵、额外发射时刻、弹种速度与长激光法力；文件缺失或字段异常时使用内置默认值。
 */
public final class TuningTable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RESOURCE = "/assets/touhou_spell_danmaku/ammo_stats.json";
    private static final JsonObject ROOT = load();

    private TuningTable() {
    }

    private static JsonObject load() {
        try (var stream = TuningTable.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                LOGGER.warn("[danmaku] {} 不存在，使用内置默认数值", RESOURCE);
                return new JsonObject();
            }
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception error) {
            LOGGER.warn("[danmaku] {} 读取失败，使用内置默认数值", RESOURCE, error);
            return new JsonObject();
        }
    }

    private static JsonObject object(String key) {
        JsonElement element = ROOT.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
    }

    public static double laserManaCost() {
        JsonElement element = ROOT.get("laser_mana_cost");
        return element != null && element.isJsonPrimitive() ? element.getAsDouble() : 40.0;
    }

    public static int cooldown(boolean mainLaser, boolean optionLaser) {
        String key = (mainLaser ? "B" : "A") + (optionLaser ? "B" : "A");
        JsonElement element = object("cooldowns").get(key);
        if (element != null && element.isJsonPrimitive()) {
            return element.getAsInt();
        }
        return switch (key) {
            case "AB" -> 40;
            case "BA", "BB" -> 80;
            default -> 20;
        };
    }

    public static int[] extraMain(boolean mainLaser, boolean optionLaser) {
        return ticks("extra_main", (mainLaser ? "B" : "A") + (optionLaser ? "B" : "A"), new int[0]);
    }

    public static int[] extraOption(boolean mainLaser, boolean optionLaser) {
        String key = (mainLaser ? "B" : "A") + (optionLaser ? "B" : "A");
        int[] fallback = switch (key) {
            case "BA" -> new int[]{20, 40, 60};
            case "BB" -> new int[]{40};
            default -> new int[0];
        };
        return ticks("extra_option", key, fallback);
    }

    private static int[] ticks(String group, String key, int[] fallback) {
        JsonElement element = object(group).get(key);
        if (element == null || !element.isJsonArray()) {
            return fallback;
        }
        JsonArray array = element.getAsJsonArray();
        int[] out = new int[array.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = array.get(i).getAsInt();
        }
        return out;
    }

    public static float speedMod(String ammoName) {
        JsonElement element = object("speed_mod").get(ammoName);
        if (element != null && element.isJsonPrimitive()) {
            return element.getAsFloat();
        }
        return switch (ammoName) {
            case "BUTTERFLY" -> 0.3F;
            case "SPARK" -> 2.0F;
            case "STAR" -> 1.5F;
            default -> 1.0F;
        };
    }
}
