package g_mungus.meat_sinytra_patcher.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import g_mungus.meat_sinytra_patcher.GeneralOreDustSmeltingHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Reimplements the ore-dust smelting fix from neepmeat's AbstractFurnaceBlockEntityMixin.
 *
 * The original Fabric mixin used @WrapOperation targeting Recipe.getResultItem(RegistryAccess),
 * but on this Forge build AbstractFurnaceBlockEntity.canBurn/burn call Recipe.assemble(Container, RegistryAccess)
 * instead. The @Local(argsOnly=true) capture also failed under Sinytra remapping.
 * This mixin targets the Forge-native (Mojang-mapped) instance methods directly.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {

    @WrapOperation(
            method = "canBurn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/Recipe;assemble(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack patcher$handleOreDustSmeltingCanBurn(
            Recipe<?> instance,
            Container container,
            RegistryAccess registryAccess,
            Operation<ItemStack> original,
            @Local(argsOnly = true) NonNullList<ItemStack> inventory
    ) {
        return GeneralOreDustSmeltingHelper.handleGetOutput(
                instance, registryAccess, inventory,
                () -> original.call(instance, container, registryAccess)
        );
    }

    @WrapOperation(
            method = "burn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/Recipe;assemble(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack patcher$handleOreDustSmeltingBurn(
            Recipe<?> instance,
            Container container,
            RegistryAccess registryAccess,
            Operation<ItemStack> original,
            @Local(argsOnly = true) NonNullList<ItemStack> inventory
    ) {
        return GeneralOreDustSmeltingHelper.handleGetOutput(
                instance, registryAccess, inventory,
                () -> original.call(instance, container, registryAccess)
        );
    }
}
