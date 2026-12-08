package dev.lumenmc.tidyup.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Window position/size (moves with the recipe book) and the slot under the cursor. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos") int lumentidyup$leftPos();
    @Accessor("topPos") int lumentidyup$topPos();
    @Accessor("imageWidth") int lumentidyup$imageWidth();
    @Accessor("imageHeight") int lumentidyup$imageHeight();
    @Accessor("hoveredSlot") Slot lumentidyup$hoveredSlot();
}
