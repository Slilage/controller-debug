package com.yeh.mzmix2024.displayfix.refactor.core;

/** MzMIX2024 realtime speed: DIS board 0x01, register 0x26, u16 LE, value/10 = km/h.
 *  Source: NinebotLab register table {board=1, reg=38, "当前车速", /10, "km/h"}
 *  and manual frame 5A A5 01 3E 01 01 26 02. Read-only polling, no writes. */
public final class SpeedProtocol {
    public static final int DIS_BOARD = 0x01;
    public static final int REG_CURRENT_SPEED = 0x26;
    public static final int REG_MAX_SPEED = 0x24;
    public static final int REG_AVG_SPEED = 0x27;
    public static final int REG_BATTERY = 0xB5;
    /** Vehicle current power: DIS 0xBD (189), i16 LE. NinebotLab
     *  register table {1,189, current power, scale 1, unit
     *  unconfirmed}; shown as watts, current = watts/voltage.
     *  Scaling still needs vehicle confirmation. */
    public static final int REG_POWER = 0xBD;
    /** Instrument (DIS board 0x01) voltage: reg 0xB1, u16 LE, /10 = V.
     *  NinebotLab register table: {1, 177, "铅酸电池电压", /10, "V"};
     *  manual frame 5A A5 01 3E 01 01 B1 02. Instrument zone reads
     *  voltage from the vehicle only. Whether a lithium MzMIX2024 reports pack voltage on
     *  this register is unconfirmed until vehicle test; invalid/zero
     *  shows as no value instead of substituting another source. */
    public static final int REG_DIS_VOLTAGE = 0xB1;
    /** Poll cadence: 100 ms, faster than human reaction; gauge interpolates. */
    public static final long POLL_INTERVAL_MS = 100L;
    private SpeedProtocol() {}
    public static byte[] readRequest() {
        return new byte[]{0x5A, (byte)0xA5, 0x01, 0x3E, DIS_BOARD, 0x01, REG_CURRENT_SPEED, 0x02};
    }
    public static boolean isReply(byte[] f) {
        return f != null && f.length >= 9
            && (f[0]&255)==0x5A && (f[1]&255)==0xA5
            && (f[3]&255)==DIS_BOARD && (f[4]&255)==0x3E
            && (f[6]&255)==REG_CURRENT_SPEED;
    }
    /** @return km/h with one decimal, e.g. raw 426 -> 42.6 */
    public static double parseKmh(byte[] f) {
        if (!isReply(f)) throw new IllegalArgumentException("速度回帧无效");
        int raw = (f[7]&255) | ((f[8]&255) << 8);
        return raw / 10.0;
    }
}
