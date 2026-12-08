package dev.lumenmc.tidyup.client;

import dev.lumenmc.tidyup.net.OpRequest;
import dev.lumenmc.tidyup.net.ServerInfo;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** What the connected server told us. */
public final class ClientState {
    private static ServerInfo info;

    private ClientState() {}

    public static void setInfo(ServerInfo i) { info = i; }
    public static void reset() { info = null; }

    /** True when the server has LumenTidyUp and allows it: the fast path is available. */
    public static boolean fastPath() {
        return info != null && info.enabled() && ClientPlayNetworking.canSend(OpRequest.TYPE);
    }
}
