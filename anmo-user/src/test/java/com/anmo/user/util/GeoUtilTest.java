package com.anmo.user.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeoUtilTest {

    @Test
    void etaMinutesRoundsUpWithBuffer() {
        // 1500m @30km/h = 3min + 5min buffer = 8
        assertEquals(8, GeoUtil.etaMinutes(1500, 30, 5));
        // 2000m @30km/h = 4min + 5 = 9
        assertEquals(9, GeoUtil.etaMinutes(2000, 30, 5));
        // 1999m 向上取整 = 4min + 5 = 9
        assertEquals(9, GeoUtil.etaMinutes(1999, 30, 5));
    }

    @Test
    void etaNeverBelowOneMinute() {
        assertTrue(GeoUtil.etaMinutes(0, 30, 0) >= 1);
    }

    @Test
    void formatDistance() {
        assertEquals("800m", GeoUtil.formatDistance(800));
        assertEquals("2.0km", GeoUtil.formatDistance(2000));
        assertEquals("1.5km", GeoUtil.formatDistance(1500));
    }
}
