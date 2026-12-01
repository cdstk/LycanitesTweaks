package lycanitestweaks.mixin.lycanitestweaksminor.bosstweaks;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lycanitestweaks.handlers.ForgeConfigHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// In case config enabled other modifiers, chain Default -> separate -> attr mod only -> level mod scaled
@Mixin(value = BaseCreatureEntity.class, priority = 1002)
public abstract class BaseCreatureEntity_DPSLimitHPScaleMixin extends EntityLiving {

    // "Boss DPS Limit Scale With Modifiers (Vanilla)" in Integration Config

    @Shadow(remap = false)
    public int damageMax;
    @Shadow(remap = false)
    public float damageLimit;

    public BaseCreatureEntity_DPSLimitHPScaleMixin(World world) {
        super(world);
    }

    @Inject(
            method = "isEntityInvulnerable",
            at = @At("HEAD")
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_isEntityInvulnerableDPSLimitModified(DamageSource source, CallbackInfoReturnable<Boolean> cir){
        if(this.damageLimit != 0F || this.damageMax != 0) {
            IAttributeInstance maxHealth = this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);

            double healthRatio = 1.0D;
            // add_multiplied_base
            for (AttributeModifier modifier : maxHealth.getModifiersByOperation(1)) {
                healthRatio += modifier.getAmount();
            }
            // add_multiplied_total
            for (AttributeModifier modifier : maxHealth.getModifiersByOperation(2)) {
                healthRatio *= 1.0D + modifier.getAmount();
            }

            if (healthRatio > 1.0D) {
                if(this.damageMax != 0) this.damageMax = (int) (healthRatio * BaseCreatureEntity.BOSS_DAMAGE_LIMIT);
                if(this.damageLimit != 0F) {
                    if(ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossDamageCapSplit) this.damageLimit = (float) (healthRatio * ForgeConfigHandler.majorFeaturesConfig.bossConfig.bossDamageDPSCap);
                    else this.damageLimit = (float) (healthRatio * BaseCreatureEntity.BOSS_DAMAGE_LIMIT);
                }
            }
        }
    }
}
