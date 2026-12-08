package dev.lumenmc.tidyup.compat;

import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Optional LumenBackpacks support. This class never mentions the mod's types: every call checks that the mod is
 * loaded and only then goes to {@link LumenBackpacksImpl}, the one class that references it. Without the mod nothing changes.
 */
public final class LumenBackpacksCompat {
    private static final boolean PRESENT = FabricLoader.getInstance().isModLoaded("lumenbackpacks");
    /** Cleared for good the first time the installed LumenBackpacks turns out not to match the API we were built against. */
    private static volatile boolean LOADED = PRESENT;

    private LumenBackpacksCompat() {}

    public static boolean loaded() { return LOADED; }

    /**
     * Runs a call into LumenBackpacksImpl. If the installed LumenBackpacks is older or newer than the version this was built
     * for (a missing class or method surfaces as a LinkageError, an Error that would otherwise escape the packet handler or
     * the server tick), the integration switches itself off with one warning and {@code fallback} is returned. The rest of
     * LumenTidyUp keeps working.
     */
    static <T> T guard(java.util.function.Supplier<T> call, T fallback) {
        if (!LOADED) return fallback;
        return LinkageGuard.call(call, fallback, e -> {
            LOADED = false;
            dev.lumenmc.tidyup.LumenTidyUp.LOGGER.warn("The installed LumenBackpacks does not match what LumenTidyUp was built for (0.4.0 needed); backpack support is switched off", e);
        });
    }

    public static boolean isBackpackMenu(AbstractContainerMenu menu) {
        return LOADED && guard(() -> LumenBackpacksImpl.isBackpackMenu(menu), false);
    }

    /**
     * In a LumenBackpacks window (server side) returns slots over the backpack's WHOLE storage, scrolled out rows included,
     * and never the control row, power or tool slot; other menus pass through. If the installed mod does not match, this one call returns
     * nothing (the operation does nothing) rather than guessing which slots are safe, and the integration switches itself off.
     */
    public static List<Slot> filter(AbstractContainerMenu menu, List<Slot> other) {
        return LOADED ? guard(() -> LumenBackpacksImpl.filter(menu, other), List.<Slot>of()) : other;
    }

    /** False the first time the installed LumenBackpacks turns out to have no size cap (older than 0.4.2): then there is none to respect. */
    private static volatile boolean CAP = PRESENT;

    /** Whether {@code slot} is one of the storage slots {@link #filter} builds over an open backpack. */
    public static boolean isStorage(Slot slot) {
        return LOADED && guard(() -> LumenBackpacksImpl.isStorage(slot), false);
    }

    /**
     * Whether {@code slot} may come to hold {@code stack} without taking the backpack over LumenBackpacks' size cap. Always true for
     * slots that are not backpack storage. Only for items that ADD to the backpack: rearranging what is already inside never asks.
     */
    public static boolean fitsSize(Slot slot, ItemStack stack) {
        if (!LOADED || !CAP) return true;
        return LinkageGuard.call(() -> LumenBackpacksImpl.fitsSize(slot, stack), true, e -> {
            CAP = false;
            dev.lumenmc.tidyup.LumenTidyUp.LOGGER.warn("The installed LumenBackpacks has no backpack size limit (0.4.2 added it); not checking it", e);
        });
    }

    /** After an operation in a backpack window: resends the full window state. No-op elsewhere. */
    public static void resync(AbstractContainerMenu menu) {
        if (LOADED) guard(() -> { LumenBackpacksImpl.resync(menu); return null; }, null);
    }

    /**
     * Tops up (or, for an empty slot, refills with the type of {@code like}) one slot from the player's backpacks and
     * the shulkers inside them. Server side. Returns how many items moved.
     */
    public static int refill(ServerPlayer player, Slot slot, ItemStack like, boolean allowShulkers) {
        return LOADED ? guard(() -> LumenBackpacksImpl.refill(player, slot, like, allowShulkers), 0) : 0;
    }
}
