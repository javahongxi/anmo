package com.anmo.user.util;

/**
 * 距离与到达时间工具。
 */
public final class GeoUtil {

    private GeoUtil() {
    }

    /**
     * 预计到达分钟数 = 直线距离 / 平均时速 + 固定准备时间，至少 1 分钟。
     */
    public static int etaMinutes(double distanceMeters, int avgSpeedKmh, int bufferMinutes) {
        double travelMinutes = distanceMeters / 1000.0 / avgSpeedKmh * 60;
        return Math.max(1, (int) Math.ceil(travelMinutes) + bufferMinutes);
    }

    /**
     * 距离展示文本：1km 内显示米，否则保留 1 位小数的公里。
     */
    public static String formatDistance(long meters) {
        if (meters < 1000) {
            return meters + "m";
        }
        return String.format("%.1fkm", meters / 1000.0);
    }
}
