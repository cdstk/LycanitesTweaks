package lycanitestweaks.mixin.lycanitestweakscore.assetload;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.ExtendedEntity;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import com.lycanitesmobs.core.item.equipment.features.ProjectileEquipmentFeature;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import lycanitestweaks.util.IIndexedVariant_AdditionalMixin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ProjectileEquipmentFeature.class)
public abstract class ProjectileEquipmentFeature_ConfigMixin implements IIndexedVariant_AdditionalMixin {

    @Unique
    private static final String REQUIRE_TARGET_JSON = LycanitesTweaks.MODID + ":requiresLastHitTarget";

    @Unique
    private boolean lycanitesTweaks$requireLastTarget = false;
    @Unique
    private List<ProjectileBehaviour> lycanitesTweaks$projectileInstanceBehaviors = null;

    @Inject(
            method = "loadFromJSON",
            at = @At("TAIL"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsProjectileEquipmentFeature_loadFromJSONAdditional(JsonObject json, CallbackInfo ci){
        this.lycanitesTweaks$requireLastTarget = json.has(REQUIRE_TARGET_JSON) && json.get(REQUIRE_TARGET_JSON).getAsBoolean();

        this.lycanitesTweaks$projectileInstanceBehaviors = IIndexedVariant_AdditionalMixin.readProjectileBehaviours(json);
    }

    @Inject(
            method = "onUsePrimary",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/ExtendedEntity;setProjectileCooldown(ILjava/lang/String;I)V"),
            cancellable = true,
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsProjectileEquipmentFeature_onUsePrimaryNeedLastTarget(World world, EntityPlayer shooter, EnumHand hand, CallbackInfoReturnable<Boolean> cir){
        if(this.lycanitesTweaks$requireLastTarget && lycanitesTweaks$getValidLastAttackEntity(shooter) == null) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "onHoldSecondary",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/ExtendedEntity;setProjectileCooldown(ILjava/lang/String;I)V"),
            cancellable = true,
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsProjectileEquipmentFeature_onHoldSecondaryNeedLastTarget(EntityLivingBase shooter, int count, CallbackInfoReturnable<Boolean> cir){
        if(this.lycanitesTweaks$requireLastTarget && lycanitesTweaks$getValidLastAttackEntity(shooter) == null) {
            cir.setReturnValue(false);
        }
    }

    @ModifyArg(
            method = "fireProjectile",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z")
    )
    private Entity lycanitesTweaks_lycanitesMobsProjectileEquipmentFeature_fireProjectileAdditional(Entity entityIn){
        if(entityIn instanceof BaseProjectileEntity) {
            BaseProjectileEntity projectile = (BaseProjectileEntity) entityIn;
            Entity target = lycanitesTweaks$getValidLastAttackEntity(projectile.getThrower());

            ICustomProjectileEntity_InstanceModificationMixin.initProjectileModifications(
                    projectile,
                    entityIn.getEntityWorld(),
                    target,
                    this.lycanitesTweaks$getProjectileBehaviours()
            );
        }
        return entityIn;
    }

    @Unique
    @Override
    public String lycanitesTweaks$getAttackRangedSimpleOverride() {
        return null;
    }

    @Unique
    @Override
    public ProjectileInfo lycanitesTweaks$getAttackRangedFullOverride(String replacingName) {
        return null;
    }

    @Unique
    @Override
    public List<ProjectileBehaviour> lycanitesTweaks$getProjectileBehaviours() {
        return this.lycanitesTweaks$projectileInstanceBehaviors;
    }

    @Unique
    @Override
    public ProjectileInfo lycanitesTweaks$createAttackRangedFullOverride(ProjectileInfo baseInfo) {
        return null;
    }

    @Unique
    private EntityLivingBase lycanitesTweaks$getValidLastAttackEntity(EntityLivingBase entity) {
        ExtendedEntity extendedEntity = ExtendedEntity.getForEntity(entity);
        return extendedEntity != null
                && extendedEntity.lastAttackedEntity != null
                && extendedEntity.lastAttackedEntity.isEntityAlive()
                && entity.canEntityBeSeen(extendedEntity.lastAttackedEntity)
                ? extendedEntity.lastAttackedEntity
                : null;
    }
}
