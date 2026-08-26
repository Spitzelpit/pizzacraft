package de.jamie.pizzamod.block.entity;

import de.jamie.pizzamod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * M3: Mühlstein. Mahlt Weizen zu Mehl (3-s-Timer), Trichter-fähig:
 * Eingabe von oben, Ausgabe nach unten, keine Seiten.
 */
public class MillstoneBlockEntity extends BlockEntity implements WorldlyContainer {

    public static final int GRIND_TIME_TICKS = 60; // 3 Sekunden @ 20 TPS

    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;

    private static final int[] SLOTS = {INPUT_SLOT, OUTPUT_SLOT};
    private static final int[] INPUT_ONLY = {INPUT_SLOT};
    private static final int[] OUTPUT_ONLY = {OUTPUT_SLOT};

    private ItemStack input = ItemStack.EMPTY;
    private ItemStack output = ItemStack.EMPTY;
    private int grindProgress = 0;

    public MillstoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILLSTONE, pos, state);
    }

    // ------------------------------------------------------------------
    // Mahl-Logik
    // ------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MillstoneBlockEntity be) {
        boolean wasGrinding = be.isGrinding();
        // Nicht weitermahlen, wenn der Ausgangsslot voll ist (sonst Overflow ueber 64).
        boolean outputFull = !be.output.isEmpty()
                && be.output.getCount() >= be.output.getMaxStackSize();
        if (!be.isGrindable(be.input) || outputFull) {
            if (wasGrinding) {
                be.grindProgress = 0;
                be.setChanged();
            }
            return;
        }

        be.grindProgress++;
        if (be.grindProgress >= GRIND_TIME_TICKS) {
            be.grindProgress = 0;
            be.input.shrink(1);
            if (be.output.isEmpty()) {
                be.output = new ItemStack(ModItems.FLOUR);
            } else {
                be.output.grow(1);
            }
            level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS,
                    0.7F, 0.8F + level.random.nextFloat() * 0.2F);
        }
        be.setChanged();
    }

    /** Nur Weizen wird gemahlen – unabhängig von der Stapelgröße im Eingabeslot. */
    public boolean isGrindable(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.WHEAT);
    }

    /**
     * Nachlegen per Rechtsklick/Trichter: nur Weizen und nur, solange der
     * Eingabeslot den Stapel noch aufnehmen kann.
     */
    public boolean canGrind(ItemStack stack) {
        return isGrindable(stack) && stack.getCount() < stack.getMaxStackSize();
    }

    public boolean isGrinding() {
        return grindProgress > 0;
    }

    // ------------------------------------------------------------------
    // Zugriff für MillstoneBlock (Rechtsklick)
    // ------------------------------------------------------------------

    public ItemStack getOutput() {
        return output;
    }

    /** Nimmt die komplette Ausgabe heraus. */
    public ItemStack takeOutput() {
        ItemStack taken = output;
        output = ItemStack.EMPTY;
        setChanged();
        return taken;
    }

    /** Legt genau ein Item als neuen Eingabeslot ab (Slot muss leer sein). */
    public void setInput(ItemStack stack) {
        input = stack;
        setChanged();
    }

    public float getGrindProgress() {
        return GRIND_TIME_TICKS == 0 ? 0 : (float) grindProgress / GRIND_TIME_TICKS;
    }

    // ------------------------------------------------------------------
    // NBT
    // ------------------------------------------------------------------

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        input = tag.contains("Input") ? ItemStack.of(tag.getCompound("Input")) : ItemStack.EMPTY;
        output = tag.contains("Output") ? ItemStack.of(tag.getCompound("Output")) : ItemStack.EMPTY;
        grindProgress = tag.getInt("GrindProgress");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!input.isEmpty()) {
            tag.put("Input", input.save(new CompoundTag()));
        }
        if (!output.isEmpty()) {
            tag.put("Output", output.save(new CompoundTag()));
        }
        tag.putInt("GrindProgress", grindProgress);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
    }

    /** Droppt den Inhalt beim Abbauen (aufgerufen aus MillstoneBlock#onRemove). */
    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), input);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), output);
    }

    // ------------------------------------------------------------------
    // WorldlyContainer (Trichter-Support)
    // ------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public boolean isEmpty() {
        return input.isEmpty() && output.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == OUTPUT_SLOT ? output : input;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = getItem(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = stack.split(Math.min(amount, stack.getCount()));
        if (!taken.isEmpty()) {
            setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = getItem(slot);
        setItem(slot, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == OUTPUT_SLOT) {
            output = stack;
        } else {
            input = stack;
        }
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        input = ItemStack.EMPTY;
        output = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        // Wichtig: Trichter von OBEN schieben durch die Unterseite unseres
        // Blocks - deshalb alle Slots fuer jede Richtung freigeben und die
        // Kontrolle ueber canPlace/canTake machen.
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot == INPUT_SLOT && canGrind(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot == OUTPUT_SLOT;
    }
}
