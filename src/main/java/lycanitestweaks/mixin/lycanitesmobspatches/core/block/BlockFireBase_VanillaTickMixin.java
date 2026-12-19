package lycanitestweaks.mixin.lycanitesmobspatches.core.block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.block.BlockBase;
import com.lycanitesmobs.core.block.BlockFireBase;
import com.lycanitesmobs.core.info.ModInfo;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(BlockFireBase.class)
public abstract class BlockFireBase_VanillaTickMixin extends BlockBase {

    @Shadow(remap = false) public int agingRate;
    @Shadow(remap = false) protected abstract boolean canNeighborCatchFire(World worldIn, BlockPos pos);

    public BlockFireBase_VanillaTickMixin(Material material, ModInfo group, String name) {
        super(material, group, name);
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN"),
            remap = false
    )
    public void lycanitesTweaks_lycanitesMobsBlockFireBase_initOpacity(Material material, ModInfo group, String name, CallbackInfo ci){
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

    @ModifyExpressionValue(
            method = "updateTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;getValue(Lnet/minecraft/block/properties/IProperty;)Ljava/lang/Comparable;", ordinal = 0)
    )
    private Comparable<Boolean> lycanitesTweaks_lycanitesMobsBlockFireBase_updateTickCheckerboardStatic(Comparable<Boolean> isStatic, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) IBlockState blockState){
        return isStatic.equals(true) && lycanitesTweaks$isAllowedStaticCheckerboard(pos);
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
            if(lycanitesTweaks$isChunkBorder(pos))
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
            else
                world.setBlockToAir(pos);
        }
    }

    private static boolean lycanitesTweaks$isChunkBorder(BlockPos pos) {
        int x = pos.getX() & 15;
        int z = pos.getZ() & 15;
        return x == 0 || x == 15 || z == 0 || z == 15;
    }

    // 1.12 meta data 0 to 15 can't support the other properties. Generating multiple Boss Arenas can build up a queued chain of updates upon reload, checkerboard the possible static state
    @Unique
    private static boolean lycanitesTweaks$isAllowedStaticLattice(BlockPos pos) {
        return ((pos.getX() + pos.getY() + pos.getZ()) & 1) == 0;
    }

    @Unique
    private static boolean lycanitesTweaks$isAllowedStaticCheckerboard(BlockPos pos) {
        return ((pos.getX() + pos.getZ()) & 1) == 0;
    }
}
