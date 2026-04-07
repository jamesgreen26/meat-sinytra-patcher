package g_mungus.meat_sinytra_patcher;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import java.util.List;

public class MilkMixinCanceller implements MixinCanceller {
    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        return mixinClassName.equals("io.github.tropheusj.milk.mixin.EntityMixin")
                || mixinClassName.equals("com.neep.neepmeat.mixin.AbstractFurnaceBlockEntityMixin");
    }
}
