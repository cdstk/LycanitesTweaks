package lycanitestweaks.mixin.lycanitestweaksminor.customfirenobreakcollision;

import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.block.BlockBase;
import com.lycanitesmobs.core.block.BlockFireBase;
import com.lycanitesmobs.core.info.ModInfo;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(BlockFireBase.class)
public abstract class BlockFireBase_ExtinguishByWorldMixin extends BlockBase {

    // TODO Split into explicit patch config

    @Shadow(remap = false) public int agingRate;
    @Shadow(remap = false) protected abstract boolean canNeighborCatchFire(World worldIn, BlockPos pos);

    public BlockFireBase_ExtinguishByWorldMixin(Material material, ModInfo group, String name) {
        super(material, group, name);
    }

    // Intended to fix explosion damage calc treating custom fire as a full explosion damage blocker
    // Highly advised to pair with lycanitestweaks.mixin.vanilla.WorldExtinguishLycanitesFire
    //      AKA Mixin 'Lycanites Fire Extinguish (Vanilla)'
    @Inject(
            method = "<init>",
            at = @At("RETURN"),
            remap = false
    )
    public void lycanitesTweaks_lycanitesMobsBlockFireBase_initVanillaLike(Material material, ModInfo group, String name, CallbackInfo ci){
        this.noBreakCollision = true;
        this.setLightOpacity(0);
    }

    @Inject(
            method = "onBlockAdded",
            at = @At("HEAD"),
            cancellable = true
    )
    public void lycanitesTweaks_lycanitesMobsBlockFireBase_onBlockAddedSelfRemove(World world, BlockPos pos, IBlockState state, CallbackInfo ci){
        if(!world.getBlockState(pos.down()).isTopSolid() && !this.canNeighborCatchFire(world, pos)) {
            world.setBlockToAir(pos);
            ci.cancel();
        }
    }

    @Inject(
            method = "updateTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(Lnet/minecraft/util/math/BlockPos;)Z", ordinal = 1),
            cancellable = true
    )
    private void lycanitesTweaks_lycanitesMobsBlockFireBase_updateTickSetToAirReturn(World world, BlockPos pos, IBlockState blockState, Random rand, CallbackInfo ci){
        world.setBlockToAir(pos);
        ci.cancel();
    }

    @ModifyArg(
            method = "updateTick",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"),
            index = 0
    )
    private int lycanitesTweaks_lycanitesMobsBlockFireBase_updateTickClampAge(int variable, @Local int age){
        if(this.agingRate != 0) {
            variable = Math.max(age + 1, variable); // Always at least +1 age if set
        }
        return Math.min(variable, 15);
    }

    @ModifyConstant(
            method = "updateTick",
            constant = @Constant(intValue = 15, ordinal = 1)
    )
    private int lycanitesTweaks_lycanitesMobsBlockFireBase_updateTickFixMax(int constant){
        return 0;
    }

    @Inject(
            method = "canPlaceBlockAt",
            at = @At("HEAD"),
            cancellable = true
    )
    public void lycanitesTweaks_lycanitesMobsBlockFireBase_canPlaceBlockAtNoTryBlock(World world, BlockPos pos, CallbackInfoReturnable<Boolean> ci){
        ci.setReturnValue(world.getBlockState(pos.down()).isTopSolid() || this.canNeighborCatchFire(world, pos));
    }

    @Inject(
            method = "neighborChanged",
            at = @At("HEAD")
    )
    public void lycanitesTweaks_lycanitesMobsBlockFireBase_neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos triggerPos, CallbackInfo ci){
        if(!world.getBlockState(pos.down()).isTopSolid() && !this.canNeighborCatchFire(world, pos)) {
            world.setBlockToAir(pos);
        }
    }
}
