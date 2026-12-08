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
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("lumenbackpacks");

    private LumenBackpacksCompat() {}

    public static boolean loaded() { return LOADED; }

    public static boolean isBackpackMenu(AbstractContainerMenu menu) {
        return LOADED && LumenBackpacksImpl.isBackpackMenu(menu);
    }

    /**
     * In a LumenBackpacks window (server side) returns slots over the backpack's WHOLE storage, scrolled out rows included,
     * and never the control row, power or tool slot; other menus pass through.
     */
    public static List<Slot> filter(AbstractContainerMenu menu, List<Slot> other) {
        return LOADED ? LumenBackpacksImpl.filter(menu, other) : other;
    }

    /** After an operation in a backpack window: resends the full window state. No-op elsewhere. */
    public static void resync(AbstractContainerMenu menu) {
        if (LOADED) LumenBackpacksImpl.resync(menu);
    }

    /**
     * Tops up (or, for an empty slot, refills with the type of {@code like}) one slot from the player's backpacks and
     * the shulkers inside them. Server side. Returns how many items moved.
     */
    public static int refill(ServerPlayer player, Slot slot, ItemStack like, boolean allowShulkers) {
        return LOADED ? LumenBackpacksImpl.refill(player, slot, like, allowShulkers) : 0;
    }
}
