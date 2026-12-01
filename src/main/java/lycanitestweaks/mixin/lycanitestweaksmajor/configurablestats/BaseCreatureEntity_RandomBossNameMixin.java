package lycanitestweaks.mixin.lycanitestweaksmajor.configurablestats;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lycanitestweaks.handlers.ForgeConfigHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseCreatureEntity.class)
public abstract class BaseCreatureEntity_RandomBossNameMixin extends EntityLiving {

    @Unique
    public Integer lycanitesTweaks$prefixIndex = null;

    public BaseCreatureEntity_RandomBossNameMixin(World world) {
        super(world);
    }

    @Shadow(remap = false)
    public boolean spawnedAsBoss;

    // Will be different upon reload, but these are despawnble
    @ModifyReturnValue(
            method = "getFullName",
            at = @At("RETURN"),
            remap = false
    )
    public String lycanitesTweaks_lycanitesMobsBaseCreatureEntity_getFullNameRandomBoss(String name){
        if(this.spawnedAsBoss && !this.world.isRemote){
            if(ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.spawnedAsBossNaturalSpawnNames > 0) {
                if(this.lycanitesTweaks$prefixIndex == null)
                    this.lycanitesTweaks$prefixIndex = this.getRNG().nextInt(ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.spawnedAsBossNaturalSpawnNames);
                name = new TextComponentTranslation("creature.spawnedasboss.prefix." + this.lycanitesTweaks$prefixIndex).getFormattedText() + " " + name;
            }
        }
        return name;
    }

}
