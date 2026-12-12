package lycanitestweaks.mixin.lycanitestweaksminor.bosstweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lycanitestweaks.handlers.features.entity.ExtraBossMechanicHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = BaseCreatureEntity.class)
public abstract class BaseCreatureEntity_PerEntityHurtResistMixin extends EntityLiving {

    @Shadow(remap = false) public float damageLimit;
    @Shadow(remap = false) public int damageMax;

    @Unique
    private Map<Integer, ExtraBossMechanicHandler.HurtResistance> lycanitesTweaks$hurtResistances = null;

    public BaseCreatureEntity_PerEntityHurtResistMixin(World world) {
        super(world);
    }

    @Inject(
            method = "onLivingUpdate",
            at = @At("HEAD")
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_onLivingUpdatePerEntityHurtResistance(CallbackInfo ci){
        if(this.lycanitesTweaks$hurtResistances != null) {
            List<Integer> toRemove = new ArrayList<>();
            this.lycanitesTweaks$hurtResistances.forEach((id, entry) -> {
                entry.tick();
                if(entry.canRemove()) toRemove.add(id);
            });
            toRemove.forEach(this.lycanitesTweaks$hurtResistances::remove);
        }
    }

    @WrapOperation(
            method = "attackEntityFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z")
    )
    private boolean lycanitesTweaks_lycanitesMobsBaseCreatureEntity_attackEntityFromPerEntityHurtResistance(BaseCreatureEntity instance, DamageSource source, float amount, Operation<Boolean> original){
        EntityLivingBase attacker = null;
        boolean result;
        if(this.damageLimit > 0 || this.damageMax > 0) {
            if(this.lycanitesTweaks$hurtResistances == null) this.lycanitesTweaks$hurtResistances = new HashMap<>();

            if(source.getImmediateSource() instanceof EntityLivingBase)
                attacker = (EntityLivingBase) source.getImmediateSource();

            if(attacker == null && source.getTrueSource() instanceof EntityLivingBase)
                attacker = (EntityLivingBase) source.getTrueSource();

            if(attacker != null) {
                ExtraBossMechanicHandler.HurtResistance entry = this.lycanitesTweaks$hurtResistances.get(attacker.getEntityId());
                if(entry != null) {
                    this.hurtResistantTime = entry.hurtResistantTime;
                    this.lastDamage = entry.lastDamage;
                }
                else {
                    this.hurtResistantTime = 0;
                    this.lastDamage = 0;
                }
            }
        }

        result = original.call(instance, source, amount);

        if(this.lycanitesTweaks$hurtResistances != null) {
            if(attacker != null) {
                ExtraBossMechanicHandler.HurtResistance entry = this.lycanitesTweaks$hurtResistances.get(attacker.getEntityId());
                if(entry == null) {
                    entry = new ExtraBossMechanicHandler.HurtResistance(this.hurtResistantTime, this.lastDamage);
                }
                else {
                    entry.hurtResistantTime = this.hurtResistantTime;
                    entry.lastDamage = this.lastDamage;
                }
                this.lycanitesTweaks$hurtResistances.put(attacker.getEntityId(), entry);
            }
        }
        return result;
    }
}
