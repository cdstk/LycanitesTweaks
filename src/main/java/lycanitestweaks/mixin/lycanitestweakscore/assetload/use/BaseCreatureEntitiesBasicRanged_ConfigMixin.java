package lycanitestweaks.mixin.lycanitestweakscore.assetload.use;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.creature.*;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.ProjectileManager;
import lycanitestweaks.util.IBaseCreatureEntity_VariantConfigMixin;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import lycanitestweaks.util.IIndexedVariant_AdditionalMixin;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        EntityAfrit.class,
        EntityAmalgalich.class,
        EntityArgus.class,
        EntityArix.class,
        EntityAstaroth.class,
        EntityBehemoth.class,
        EntityBeholder.class,
        EntityBelph.class,
        EntityCacodemon.class,
        EntityClink.class,
        EntityConba.class,
        EntityDjinn.class,
        EntityEpion.class,
        EntityErepede.class,
        EntityFrostweaver.class,
        EntityGrell.class,
        EntityJengu.class,
        EntityLobber.class,
        EntityNymph.class,
        EntityPixen.class,
        EntityQuillbeast.class,
        EntityRahovart.class,
        EntityReaper.class,
        EntityReiver.class,
        EntityRemobra.class,
        EntitySylph.class,
        EntityTroll.class,
        EntityVapula.class,
        EntityWendigo.class,
        EntityWisp.class,
        EntityXaphan.class
})
public abstract class BaseCreatureEntitiesBasicRanged_ConfigMixin extends BaseCreatureEntity {

    @Unique
    private boolean lycanitesTweaks$fullOverride = false;
    @Unique
    private String lycanitesTweaks$simpleOverrideName = null;
    @Unique
    private String lycanitesTweaks$originalProjectileName = "";

    // TODO Incomplete System, RapidFire (Cinder, Ignibus, Serpix) don't pass anything to super
    public BaseCreatureEntitiesBasicRanged_ConfigMixin(World world) {
        super(world);
    }

    @Definition(id = "fireProjectile", method = "fireProjectile")
    @Expression("?.fireProjectile(?, ?, ?, ?, ?, ?, ?, ?)")
    @WrapOperation(
            method = "attackRanged",
            at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false
    )
    private BaseProjectileEntity lycanitesTweaks_lycanitesMobsBaseCreatureEntitiesBasicRanged_attackRangedJsonOverrideSimple(@Coerce BaseCreatureEntity instance, String projectileName, Entity target, float range, float angle, Vec3d offset, float velocity, float scale, float inaccuracy, Operation<BaseProjectileEntity> original){
        this.lycanitesTweaks$originalProjectileName = projectileName;
        if(this.lycanitesTweaks$fullOverride) return null;
        if(this instanceof IBaseCreatureEntity_VariantConfigMixin) {
            ((IBaseCreatureEntity_VariantConfigMixin) this).lycanitesTweaks$queueUseAttackRangedConfig();
        }

        if(this.lycanitesTweaks$simpleOverrideName == null) {
            if(this instanceof IBaseCreatureEntity_VariantConfigMixin) {
                IIndexedVariant_AdditionalMixin variantConfig = ((IBaseCreatureEntity_VariantConfigMixin) this).lycanitesTweaks$getVariantConfig();
                this.lycanitesTweaks$simpleOverrideName = "";

                if(variantConfig != null) {
                    ProjectileInfo projectileInfo = ProjectileManager.getInstance().getProjectile(projectileName);
                    if(projectileInfo != null) {
                        this.lycanitesTweaks$fullOverride = variantConfig.lycanitesTweaks$createAttackRangedFullOverride(projectileInfo) != null;
                    }

                    if(this.lycanitesTweaks$fullOverride) {
                        this.lycanitesTweaks$originalProjectileName = projectileName;
                    }
                    else {
                        this.lycanitesTweaks$simpleOverrideName = variantConfig.lycanitesTweaks$getAttackRangedSimpleOverride();
                    }
                }
            }
        }
        else
            projectileName = this.lycanitesTweaks$simpleOverrideName;

        return original.call(instance, projectileName, target, range, angle, offset, velocity, scale, inaccuracy);
    }

    @Inject(
            method = "attackRanged",
            at = @At("RETURN"),
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntitiesBasicRanged_attackRangedJsonOverrideFull(Entity target, float range, CallbackInfo ci){
        if(this.lycanitesTweaks$fullOverride) {
            if(this instanceof IBaseCreatureEntity_VariantConfigMixin) {
                IIndexedVariant_AdditionalMixin variantConfig = ((IBaseCreatureEntity_VariantConfigMixin) this).lycanitesTweaks$getVariantConfig();
                if(variantConfig != null) {
                    ProjectileInfo overrideInfo = variantConfig.lycanitesTweaks$getAttackRangedFullOverride(this.lycanitesTweaks$originalProjectileName);
                    if(overrideInfo != null) {
                        BaseProjectileEntity projectile = overrideInfo.createProjectile(this.getEntityWorld(), this);
                        ICustomProjectileEntity_InstanceModificationMixin.initProjectileModifications(
                                projectile,
                                this.getEntityWorld(),
                                target,
                                variantConfig.lycanitesTweaks$getProjectileBehaviours()
                        );
                        this.getEntityWorld().spawnEntity(projectile);
                        if(projectile.getLaunchSound() != null) {
                            this.playSound(projectile.getLaunchSound(), 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
                        }
                    }
                }
            }
        }
    }
}
