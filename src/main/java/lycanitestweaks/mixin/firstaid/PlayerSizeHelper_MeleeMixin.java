package lycanitestweaks.mixin.firstaid;

import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.goals.actions.AttackMeleeGoal;
import ichttt.mods.firstaid.FirstAid;
import ichttt.mods.firstaid.FirstAidConfig;
import ichttt.mods.firstaid.api.IDamageDistribution;
import ichttt.mods.firstaid.api.enums.EnumPlayerPart;
import ichttt.mods.firstaid.common.AABBAlignedBoundingBox;
import ichttt.mods.firstaid.common.damagesystem.distribution.StandardDamageDistribution;
import ichttt.mods.firstaid.common.util.CommonUtils;
import ichttt.mods.firstaid.common.util.PlayerSizeHelper;
import lycanitestweaks.LycanitesTweaks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mixin(PlayerSizeHelper.class)
public abstract class PlayerSizeHelper_MeleeMixin {

    // Copy paste but Lycanites
    @Inject(
            method = "getMeleeDistribution",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;getImmediateSource()Lnet/minecraft/entity/Entity;"),
            cancellable = true
    )
    private static void lycanitesTweaks_firstAidPlayerSizeHelper_getMeleeDistributionLycanites(EntityPlayer player, DamageSource source, CallbackInfoReturnable<IDamageDistribution> cir, @Local Entity causingEntity){
        if(causingEntity instanceof BaseCreatureEntity && causingEntity == source.getImmediateSource()) {
            BaseCreatureEntity creature = (BaseCreatureEntity) causingEntity;
            if (creature.getAttackTarget() == player && creature.tasks.taskEntries.stream().filter(entry -> entry.using).anyMatch(prioritizedGoal -> prioritizedGoal.action instanceof AttackMeleeGoal)) {
                Map<EntityEquipmentSlot, AABBAlignedBoundingBox> boxes = PlayerSizeHelper.getBoxes(player);
                if (!boxes.isEmpty()) {
                    Set<EntityEquipmentSlot> allowedParts = new HashSet<>();
                    AxisAlignedBB modAABB = creature.getEntityBoundingBox().grow(creature.width * 2F + player.width, 0, creature.width * 2F + player.width);
                    for (Map.Entry<EntityEquipmentSlot, AABBAlignedBoundingBox> entry : boxes.entrySet()) {
                        AxisAlignedBB partAABB = entry.getValue().createAABB(player.getEntityBoundingBox());
                        if (modAABB.intersects(partAABB)) {
                            allowedParts.add(entry.getKey());
                        }
                    }
                    if (FirstAidConfig.debug) {
                        FirstAid.LOGGER.info(LycanitesTweaks.MODID + " getMeleeDistribution: Has distribution with {}", allowedParts);
                    }
                    if (allowedParts.isEmpty() && player.posY > creature.posY && (player.posY - creature.posY) < creature.width * 2F) {
                        // HACK: y is at the bottom of the aabb of mobs, so the range of mobs to your feet is larger than the range of them to your head
                        // If no matching region can be found, but the y difference is within 2 times the bb height of the attacking mob
                        // This should be accurate enough (in theory)
                        if (FirstAidConfig.debug) {
                            FirstAid.LOGGER.info(LycanitesTweaks.MODID + " Hack adding feet");
                        }
                        allowedParts.add(EntityEquipmentSlot.FEET);
                    }
                    if (!allowedParts.isEmpty() && !allowedParts.containsAll(Arrays.asList(CommonUtils.ARMOR_SLOTS))) {
                        List<Pair<EntityEquipmentSlot, EnumPlayerPart[]>> list = new ArrayList<>();
                        for (EntityEquipmentSlot allowedPart : allowedParts) {
                            list.add(Pair.of(allowedPart, CommonUtils.getPartArrayForSlot(allowedPart)));
                        }
                        cir.setReturnValue(new StandardDamageDistribution(list, true, true));
                    }
                }
            }
        }
    }
}
