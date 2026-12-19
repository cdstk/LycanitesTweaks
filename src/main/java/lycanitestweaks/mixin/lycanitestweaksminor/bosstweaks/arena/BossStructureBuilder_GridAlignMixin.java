package lycanitestweaks.mixin.lycanitestweaksminor.bosstweaks.arena;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.mobevent.effects.StructureBuilder;
import com.lycanitesmobs.core.worldgen.mobevents.AmalgalichStructureBuilder;
import com.lycanitesmobs.core.worldgen.mobevents.AsmodeusStructureBuilder;
import com.lycanitesmobs.core.worldgen.mobevents.RahovartStructureBuilder;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {
        AmalgalichStructureBuilder.class,
        AsmodeusStructureBuilder.class,
        RahovartStructureBuilder.class
})
public abstract class BossStructureBuilder_GridAlignMixin extends StructureBuilder {

    @Unique
    private BlockPos lycanitesTweaks$recenter = null;

    @WrapMethod(
            method = "build",
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsStructureBuilderBosses_buildSetGridPos(World world, EntityPlayer player, BlockPos pos, int level, int ticks, int variant, Operation<Void> original){
        if(ticks == 0) {
            this.lycanitesTweaks$recenter = null;
            if(player != null && !player.isSneaking()) {
                if(this.lycanitesTweaks$recenter == null) {
                    int radius = 1;
                    switch (this.name) {
                        case "amalgalich": radius = 30 * 2; break; // Corner is 36, pillar radius 6
                        case "rahovart": radius = 30 * 2; break; // Corner is 36, pillar radius 5
                        case "asmodeus": radius = 36 * 2; break; // Perimeter is 40, pillar radius 2
                    }

                    this.lycanitesTweaks$recenter = new BlockPos(
                            Math.round((float) (pos.getX() - 20) / radius) * radius,
                            pos.getY(),
                            Math.round((float) pos.getZ() / radius) * radius)
                    ;
                }
            }
        }

        if(this.lycanitesTweaks$recenter != null)
            pos = this.lycanitesTweaks$recenter;
        original.call(world, player, pos, level, ticks, variant);
    }

    @Inject(
            method = "build",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z", ordinal = 0)
    )
    private void lycanitesTweaks_lycanitesMobsStructureBuilderBosses_buildFireNoDamage(World world, EntityPlayer player, BlockPos pos, int level, int ticks, int variant, CallbackInfo ci, @Local BaseProjectileEntity summoningFireEffect){
        if(this.lycanitesTweaks$recenter != null)
            summoningFireEffect.setDamage(0);
    }
}
