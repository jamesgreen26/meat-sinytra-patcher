package g_mungus.meat_sinytra_patcher;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Supplier;

public class GeneralOreDustSmeltingHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger("meat_sinytra_patcher");
    private static final Class<?> RECIPE_CLASS;
    private static final MethodHandle GET_OUTPUT;

    static {
        Class<?> recipeClass = null;
        MethodHandle getOutput = null;
        try {
            recipeClass = Class.forName("com.neep.neepmeat.recipe.GeneralOreDustSmeltingRecipe");
            getOutput = MethodHandles.lookup().findVirtual(
                    recipeClass, "getOutput",
                    MethodType.methodType(ItemStack.class, RegistryAccess.class, ItemStack.class)
            );
        } catch (Exception e) {
            LOGGER.debug("GeneralOreDustSmeltingRecipe not available, ore dust smelting patch disabled", e);
        }
        RECIPE_CLASS = recipeClass;
        GET_OUTPUT = getOutput;
    }

    /**
     * @param original supplier that calls the original assemble/getResultItem for fallback
     */
    public static ItemStack handleGetOutput(
            Recipe<?> recipe,
            RegistryAccess registryAccess,
            NonNullList<ItemStack> inventory,
            Supplier<ItemStack> original
    ) {
        if (RECIPE_CLASS != null && RECIPE_CLASS.isInstance(recipe) && GET_OUTPUT != null) {
            try {
                return (ItemStack) GET_OUTPUT.invoke(recipe, registryAccess, inventory.get(0));
            } catch (Throwable e) {
                LOGGER.warn("Failed to get output for GeneralOreDustSmeltingRecipe", e);
            }
        }
        return original.get();
    }
}
