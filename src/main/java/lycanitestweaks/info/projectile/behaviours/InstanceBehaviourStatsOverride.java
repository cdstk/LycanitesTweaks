package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.entity.CustomProjectileEntity;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import lycanitestweaks.util.Helpers;
import lycanitestweaks.util.ICustomProjectileEntity_InstanceModificationMixin;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class InstanceBehaviourStatsOverride extends AdditionalProjectileBehaviour {

    private JsonObject config = null;

    @Override
    public void loadFromJSON(JsonObject json) {
        this.config = json;
    }

    @Override
    public void onInitialShoot(BaseProjectileEntity projectile, World world, @Nullable EntityLivingBase target) {
        if(world.isRemote) return;
        if(this.config == null) return;

        if(projectile instanceof ICustomProjectileEntity_InstanceModificationMixin && projectile instanceof CustomProjectileEntity) {
            ProjectileInfo mergedInfo  = Helpers.createProjectileInfoCopy(((CustomProjectileEntity) projectile).projectileInfo, this.config);

            ICustomProjectileEntity_InstanceModificationMixin instanceModification = (ICustomProjectileEntity_InstanceModificationMixin) projectile;
            instanceModification.lycanitesTweaks$applyProjectileInfoOverride(mergedInfo);
        }
    }
}
