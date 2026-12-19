package dev.backrooms.net;

/** 客戶端目前的理智值（伺服器同步過來）。 */
public final class ClientSanity {
    public static volatile float value = 100f;
    private ClientSanity() {}
}
