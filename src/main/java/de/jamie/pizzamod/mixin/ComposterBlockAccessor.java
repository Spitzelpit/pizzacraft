package de.jamie.pizzamod.mixin;

import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ComposterBlock.class)
public interface ComposterBlockAccessor {

    @Accessor("COMPOSTABLES")
    static Object2FloatMap<ItemLike> pizzamod$getCompostables() {
        throw new AssertionError();
    }
}
