package lycanitestweaks.mixin.lycanitestweakscore.assetload.read;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.info.CreatureInfo;
import com.lycanitesmobs.core.info.Subspecies;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.util.Helpers;
import lycanitestweaks.util.IIndexedVariant_AdditionalMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Subspecies.class)
public abstract class Subspecies_ConfigMixin implements IIndexedVariant_AdditionalMixin {

    @Unique
    private String lycanitesTweaks$attackRangedSimple = null;
    @Unique
    private String lycanitesTweaks$fullyReplacingName = null;
    @Unique
    private JsonObject lycanitesTweaks$attackRangedFullConfig = null;
    @Unique
    private ProjectileInfo lycanitesTweaks$attackRangedFull = null;

    @Unique
    private List<ProjectileBehaviour> lycanitesTweaks$projectileInstanceBehaviors = null;

    @Inject(
            method = "createFromJSON",
            at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonObject;has(Ljava/lang/String;)Z", ordinal = 1),
            remap = false
    )
    private static void lycanitesTweaks_lycanitesMobsSubspecies_createFromJSONBehaviorOverride(CreatureInfo creatureInfo, JsonObject json, CallbackInfoReturnable<Subspecies> cir, @Local Subspecies subspecies){
        Subspecies_ConfigMixin instance = (Subspecies_ConfigMixin) (Object) subspecies;

        instance.lycanitesTweaks$attackRangedSimple = IIndexedVariant_AdditionalMixin.readAttackRangedOverride(json);
        instance.lycanitesTweaks$projectileInstanceBehaviors = IIndexedVariant_AdditionalMixin.readProjectileBehaviours(json);

        instance.lycanitesTweaks$attackRangedFullConfig = IIndexedVariant_AdditionalMixin.readProjectileInfo(json);
    }

    @Unique
    @Override
    public String lycanitesTweaks$getAttackRangedSimpleOverride() {
        return this.lycanitesTweaks$attackRangedSimple;
    }

    @Unique
    @Override
    public ProjectileInfo lycanitesTweaks$getAttackRangedFullOverride(String replacingName) {
        return replacingName.equals(this.lycanitesTweaks$fullyReplacingName) ? this.lycanitesTweaks$attackRangedFull : null;
    }

    @Unique
    @Override
    public List<ProjectileBehaviour> lycanitesTweaks$getProjectileBehaviours() {
        return this.lycanitesTweaks$projectileInstanceBehaviors;
    }

    @Unique
    @Override
    public ProjectileInfo lycanitesTweaks$createAttackRangedFullOverride(ProjectileInfo baseInfo) {
        if(this.lycanitesTweaks$attackRangedFullConfig != null && this.lycanitesTweaks$attackRangedFull == null) {
            this.lycanitesTweaks$attackRangedFull = Helpers.createProjectileInfoCopy(baseInfo, this.lycanitesTweaks$attackRangedFullConfig);
            this.lycanitesTweaks$fullyReplacingName = baseInfo.getName();
        }
        return this.lycanitesTweaks$attackRangedFull;
    }
}
