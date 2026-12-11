package lycanitestweaks.util;

import javax.annotation.Nullable;

public interface IBaseCreatureEntity_VariantConfigMixin {

    @Nullable
    IIndexedVariant_AdditionalMixin lycanitesTweaks$getVariantConfig();

    void lycanitesTweaks$queueUseAttackRangedConfig();
}
