package lycanitestweaks.util;

import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

// TODO Incomplete system, need parity with BaseCreatureEntity
public interface ICustomProjectileEntity_InstanceModificationMixin {

    void lycanitesTweaks$addBehavior(ProjectileBehaviour behaviour);
    List<ProjectileBehaviour> lycanitesTweaks$getAllBehaviors();

    void lycanitesTweaks$applyProjectileInfoOverride(ProjectileInfo override);

    static void fireOnInitialShoot(BaseProjectileEntity projectile, World world, @Nullable EntityLivingBase target, @Nonnull List<AdditionalProjectileBehaviour> toFire) {
        for(AdditionalProjectileBehaviour projectileBehaviour : toFire) {
            projectileBehaviour.onInitialShoot(projectile, world, target);
        }
    }

    static void initProjectileModifications(BaseProjectileEntity projectile, World world, @Nullable Entity target, @Nullable List<ProjectileBehaviour> instanceBehaviors) {
        if(projectile instanceof ICustomProjectileEntity_InstanceModificationMixin) {
            ICustomProjectileEntity_InstanceModificationMixin instanceModification = (ICustomProjectileEntity_InstanceModificationMixin) projectile;
            if(instanceBehaviors != null) {
                for(ProjectileBehaviour behaviour : instanceBehaviors) {
                    instanceModification.lycanitesTweaks$addBehavior(behaviour);
                }
            }
            ICustomProjectileEntity_InstanceModificationMixin.fireOnInitialShoot(
                    projectile,
                    world,
                    target instanceof EntityLivingBase ? (EntityLivingBase) target : null,
                    ICustomProjectileEntity_InstanceModificationMixin.getOnInitialShootFireList(projectile)
            );
        }
    }

    static List<AdditionalProjectileBehaviour> getOnInitialShootFireList(BaseProjectileEntity projectile) {
        List<AdditionalProjectileBehaviour> toFire = new ArrayList<>();
        if(projectile instanceof CustomProjectileEntity) {
            CustomProjectileEntity instance = (CustomProjectileEntity) projectile;
            for(ProjectileBehaviour behaviour : instance.projectileInfo.behaviours) {
                if(behaviour instanceof AdditionalProjectileBehaviour) {
                    toFire.add((AdditionalProjectileBehaviour) behaviour);
                }
            }
        }
//        if(projectile instanceof RapidFireProjectileEntity) {
//            // ProjectileInfo is private
//        }
        if(projectile instanceof ICustomProjectileEntity_InstanceModificationMixin) {
            ICustomProjectileEntity_InstanceModificationMixin instance = (ICustomProjectileEntity_InstanceModificationMixin) projectile;
            for(ProjectileBehaviour behaviour : instance.lycanitesTweaks$getAllBehaviors()) {
                if(behaviour instanceof AdditionalProjectileBehaviour) {
                    toFire.add((AdditionalProjectileBehaviour) behaviour);
                }
            }
        }
        return toFire;
    }
}
