package dev.backrooms.net;

/** 客戶端目前的理智值（伺服器同步過來）。 */
public final class ClientSanity {
    public static volatile float value = 100f;
    private ClientSanity() {}

    /** 注視的狀態（見 GazePayload）與開始的時間。 */
    public static int gaze;
    public static long gazeAt;
    public static void gaze(int state) { gaze = state; gazeAt = net.minecraft.Util.getMillis(); }
}
