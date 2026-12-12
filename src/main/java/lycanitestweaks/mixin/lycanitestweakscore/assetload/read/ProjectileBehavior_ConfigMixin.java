package lycanitestweaks.mixin.lycanitestweakscore.assetload.read;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileBehaviour.class)
public abstract class ProjectileBehavior_ConfigMixin {

    @ModifyReturnValue(
            method = "createFromJSON",
            at = @At(value = "RETURN", ordinal = 0),
            remap = false
    )
    private static ProjectileBehaviour lycanitesTweaks_lycanitesMobsProjectileBehaviour_createFromJSON(ProjectileBehaviour original, @Local(argsOnly = true) JsonObject json, @Local String type){
        return AdditionalProjectileBehaviour.createFromJSON(json);
    }
}
