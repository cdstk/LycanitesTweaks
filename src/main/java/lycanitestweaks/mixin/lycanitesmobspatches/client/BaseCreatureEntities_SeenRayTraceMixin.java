package lycanitestweaks.mixin.lycanitesmobspatches.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.creature.EntityConcapedeSegment;
import com.lycanitesmobs.core.entity.creature.EntityKrake;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {
        EntityConcapedeSegment.class,
        EntityKrake.class
})
public abstract class BaseCreatureEntities_SeenRayTraceMixin extends BaseCreatureEntity {

    public BaseCreatureEntities_SeenRayTraceMixin(World world) {
        super(world);
    }

    @ModifyReturnValue(
            method = "canEntityBeSeen",
            at = @At("RETURN")
    )
    private boolean lycanitesTweaks_lycanitesMobsBaseCreatureEntities_canEntityBeSeenClientRayTrace(boolean canEntityBeSeen, Entity target){
        return canEntityBeSeen || (this.world.isRemote && super.canEntityBeSeen(target));
    }
}
