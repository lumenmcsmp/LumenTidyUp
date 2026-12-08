package dev.lumenmc.tidyup.compat;

import dev.lumenmc.backpacks.BackpackLayout;
import dev.lumenmc.backpacks.BackpackMenu;
import dev.lumenmc.backpacks.api.ItemContainerView;
import dev.lumenmc.backpacks.api.ItemContainers;
import dev.lumenmc.tidyup.logic.BackpackSlots;
import dev.lumenmc.tidyup.logic.Refill;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The only class that touches LumenBackpacks types. Load it only after {@code isModLoaded("lumenbackpacks")}. */
final class LumenBackpacksImpl {
    private static final Identifier SHULKER = Identifier.withDefaultNamespace("shulker_box");

    private LumenBackpacksImpl() {}

    static boolean isBackpackMenu(AbstractContainerMenu menu) {
        return menu instanceof BackpackMenu;
    }

    static List<Slot> filter(AbstractContainerMenu menu, List<Slot> other) {
        if (!(menu instanceof BackpackMenu bm)) return other;
        // the window is a chest: view slots 0..storage-1 are storage, the control row (fillers, tool, power) follows
        return BackpackSlots.storageOnly(other, Slot::getContainerSlot, Math.min(bm.storageSlots(), BackpackLayout.STORAGE_MAX));
    }

    static int refill(ServerPlayer player, Slot slot, ItemStack like, boolean allowShulkers) {
        ItemStack cur = slot.getItem();
        ItemStack ref = cur.isEmpty() ? like : cur;
        if (ref.isEmpty()) return 0;
        int cap = Math.min(slot.getMaxStackSize(ref), ref.getMaxStackSize());
        if (cur.getCount() >= cap || (!cur.isEmpty() && !slot.mayPlace(cur))) return 0;
        if (cur.isEmpty() && !slot.mayPlace(ref)) return 0;
        // tools match by item (their damage differs); everything else must be identical
        Predicate<ItemStack> match = ref.isDamageableItem()
                ? s -> s.getItem() == ref.getItem()
                : s -> ItemStack.isSameItemSameComponents(s, ref);
        List<ItemContainerView> bags = ItemContainers.backpacksOf(player);
        List<ItemContainerView> sources = new ArrayList<>(bags);
        if (allowShulkers) {
            for (ItemContainerView bag : bags) {
                for (ItemContainerView child : bag.children()) if (SHULKER.equals(child.kind())) sources.add(child);
            }
        }
        List<Refill.Stash<ItemStack>> stashes = new ArrayList<>();
        for (ItemContainerView v : sources) stashes.add(max -> v.extract(match, max));
        int moved = Refill.topUp(cur.getCount(), cap, ItemStack::getCount, stashes, piece -> {
            ItemStack now = slot.getItem();
            if (now.isEmpty()) slot.set(piece);
            else now.grow(piece.getCount());
        });
        if (moved > 0) slot.setChanged();
        return moved;
    }
}
