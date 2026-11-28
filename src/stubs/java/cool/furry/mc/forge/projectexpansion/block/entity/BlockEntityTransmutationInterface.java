package cool.furry.mc.forge.projectexpansion.block.entity;

import moze_intel.projecte.api.ItemInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;

public class BlockEntityTransmutationInterface {
    private ItemInfo[] info;
    public UUID owner = new UUID(0L, 0L);
    public boolean getFilterStatus() { return false; }
    private ItemInfo[] fetchKnowledge() { return info; }
    private int getMaxCount(int slot) { return 0; }

    public void tickServer(Level level, BlockPos pos, BlockState state, BlockEntityTransmutationInterface be) {}
    public class ItemHandler {
        final BlockEntityTransmutationInterface this$0 = BlockEntityTransmutationInterface.this;
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
        public int getSlots() { return 0; }
        public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
    }
}
