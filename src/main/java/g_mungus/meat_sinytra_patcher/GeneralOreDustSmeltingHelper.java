package g_mungus.meat_sinytra_patcher;

import com.neep.neepmeat.recipe.GeneralOreDustSmeltingRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public class GeneralOreDustSmeltingHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger("meat_sinytra_patcher");

    // Bridge interface to avoid mapping mismatch — class_5455/class_1799 vs RegistryAccess/ItemStack
    // are the same classes at runtime; casting through Object lets the JVM resolve the method correctly.
    private interface OreDustSmeltingAccessor {
        ItemStack getOutput(RegistryAccess registryAccess, ItemStack itemStack);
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
        if (recipe instanceof GeneralOreDustSmeltingRecipe) {
            try {
                return ((OreDustSmeltingAccessor) recipe).getOutput(registryAccess, inventory.get(0));
            } catch (Throwable e) {
                LOGGER.warn("Failed to get output for GeneralOreDustSmeltingRecipe", e);
            }
        }
        return original.get();
    }
}
