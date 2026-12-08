package dev.lumenmc.tidyup.compat;

import dev.lumenmc.backpacks.BackpackLayout;
import dev.lumenmc.backpacks.BackpackMenu;
import dev.lumenmc.backpacks.BackpackRules;
import dev.lumenmc.backpacks.BackpackSize;
import dev.lumenmc.backpacks.api.ItemContainerView;
import dev.lumenmc.backpacks.api.ItemContainers;
import dev.lumenmc.tidyup.logic.BackpackSlots;
import dev.lumenmc.tidyup.logic.Refill;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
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

    /**
     * Server side: the window only shows a scrolled slice of the backpack, so the slots to act on are built over the WHOLE
     * storage container (27..108 effective slots), never over the visible rows only. Visible slots that the caller already
     * dropped (ignored slots) stay out, mapped through their real index. The control row, the power and the tool slot are
     * never part of the result. On the client (a plain chest menu) the list passes through unchanged.
     */
    static List<Slot> filter(AbstractContainerMenu menu, List<Slot> other) {
        if (!(menu instanceof BackpackMenu bm)) return other;
        int total = Math.min(bm.totalStorageSlots(), BackpackLayout.STORAGE_MAX);
        int visible = Math.min(bm.visibleStorageSlots(), bm.slots.size());
        Set<Integer> shown = new HashSet<>(), allowed = new HashSet<>();
        for (int i = 0; i < visible; i++) {
            int real = bm.slots.get(i).getContainerSlot();
            if (BackpackSlots.isStorage(real, total)) shown.add(real);
        }
        for (Slot s : other) if (s.index < visible && BackpackSlots.isStorage(s.getContainerSlot(), total)) allowed.add(s.getContainerSlot());
        List<Slot> out = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (shown.contains(i) && !allowed.contains(i)) continue;
            out.add(new StorageSlot(bm.serverContainer(), i));
        }
        return out;
    }

    /** Called after an operation in a backpack window: resends the whole state (scroll position unchanged). */
    static void resync(AbstractContainerMenu menu) {
        if (menu instanceof BackpackMenu bm) bm.broadcastFullState();
    }

    /** A slot over one real storage index of the backpack container, with the backpack's own placement rules. */
    private static final class StorageSlot extends Slot {
        private final int real;

        StorageSlot(Container c, int real) {
            super(c, real, 0, 0);
            this.real = real;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return BackpackRules.canPlace(real, stack) && LumenBackpacksCompat.fitsSize(this, stack);
        }
    }

    static boolean isStorage(Slot slot) {
        return slot instanceof StorageSlot;
    }

    static boolean fitsSize(Slot slot, ItemStack stack) {
        return !(slot instanceof StorageSlot s && s.container instanceof SimpleContainer c) || BackpackSize.fits(c.getItems(), s.real, stack);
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
