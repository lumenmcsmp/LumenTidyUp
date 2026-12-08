package dev.lumenmc.tidyup;

import dev.lumenmc.tidyup.net.OpRequest;
import dev.lumenmc.tidyup.net.OpResult;
import dev.lumenmc.tidyup.net.ServerInfo;
import dev.lumenmc.tidyup.server.ServerConfig;
import dev.lumenmc.tidyup.server.SortService;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class LumenTidyUp implements ModInitializer {
    public static final String ID = "lumentidyup";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ID);
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    @Override
    public void onInitialize() {
        dev.lumenmc.tidyup.logic.ConfigMigration.migrate(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir(), "tidyup", "lumentidyup");
        ServerConfig.load();
        PayloadTypeRegistry.serverboundPlay().register(OpRequest.TYPE, OpRequest.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpResult.TYPE, OpResult.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerInfo.TYPE, ServerInfo.CODEC);

        PayloadTypeRegistry.serverboundPlay().register(dev.lumenmc.tidyup.net.LocksSync.TYPE, dev.lumenmc.tidyup.net.LocksSync.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(dev.lumenmc.tidyup.net.LocksSync.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> dev.lumenmc.tidyup.server.LockMasks.set(ctx.player().getUUID(), payload.mask())));
        if (dev.lumenmc.tidyup.compat.LumenBackpacksCompat.loaded()) {
            net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(dev.lumenmc.tidyup.server.AutoRefill::tick);
        }
        ServerPlayNetworking.registerGlobalReceiver(OpRequest.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> handle(ctx.player(), payload)));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.getPlayer();
            if (ServerPlayNetworking.canSend(p, ServerInfo.TYPE)) {
                ServerConfig c = ServerConfig.get();
                ServerPlayNetworking.send(p, new ServerInfo(c.enabled, c.cooldownTicks));
            }
        });
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) ->
                dispatcher.register(dev.lumenmc.tidyup.command.TidyCommands.build()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            COOLDOWN.remove(handler.getPlayer().getUUID());
            dev.lumenmc.tidyup.server.LockMasks.remove(handler.getPlayer().getUUID());
            dev.lumenmc.tidyup.server.AutoRefill.forget(handler.getPlayer().getUUID());
        });
    }

    /** Validates and runs a request; always answers a client that has the mod. */
    public static SortService.Result handle(ServerPlayer player, OpRequest req) {
        ServerConfig cfg = ServerConfig.get();
        SortService.Result r;
        long now = player.level().getGameTime();
        Long until = COOLDOWN.get(player.getUUID());
        if (!cfg.enabled || !player.isAlive() || player.hasDisconnected() || player.isSpectator() || (until != null && now < until)) {
            r = new SortService.Result(SortService.REFUSED, 0);
        } else {
            COOLDOWN.put(player.getUUID(), now + cfg.cooldownTicks);
            r = SortService.run(player, req);
        }
        if (!player.hasDisconnected() && ServerPlayNetworking.canSend(player, OpResult.TYPE)) {
            ServerPlayNetworking.send(player, new OpResult(req.op(), r.status(), r.moved()));
        }
        return r;
    }
}
