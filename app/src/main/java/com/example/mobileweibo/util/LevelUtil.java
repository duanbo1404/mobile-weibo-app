package com.example.mobileweibo.util;

public final class LevelUtil {
    private LevelUtil() {
    }

    public static int levelFromScore(int score) {
        if (score >= 50) {
            return 3;
        }
        if (score >= 20) {
            return 2;
        }
        return 1;
    }

    public static String levelName(int level) {
        if (level >= 3) {
            return "Lv3 优质用户";
        }
        if (level == 2) {
            return "Lv2 活跃用户";
        }
        return "Lv1 普通用户";
    }
}
