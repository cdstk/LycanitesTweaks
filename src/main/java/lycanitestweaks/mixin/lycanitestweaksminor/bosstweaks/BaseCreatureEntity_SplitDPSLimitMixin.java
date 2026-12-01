package lycanitestweaks.mixin.lycanitestweaksminor.bosstweaks;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lycanitestweaks.handlers.ForgeConfigHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// In case config enabled other modifiers, chain Default -> separate -> attr mod only -> level mod scaled
@Mixin(value = BaseCreatureEntity.class, priority = 1001)
public abstract class BaseCreatureEntity_SplitDPSLimitMixin extends EntityLiving {

    @Shadow(remap = false)
    public int damageMax;
    @Shadow(remap = false)
    public float damageLimit;

    public BaseCreatureEntity_SplitDPSLimitMixin(World world) {
        super(world);
    }

    @Inject(
            method = "isEntityInvulnerable",
            at = @At("HEAD")
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_isEntityInvulnerableDPSLimitSplit(DamageSource source, CallbackInfoReturnable<Boolean> cir){
        if(this.damageMax != 0) this.damageMax = BaseCreatureEntity.BOSS_DAMAGE_LIMIT;
        if(this.damageLimit != 0F) this.damageLimit = ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossDamageDPSCap;
    }
}
