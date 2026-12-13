package lycanitestweaks.util;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import lycanitestweaks.util.damagesource.BaseProjectileDamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;

public class DamageSources {

    public static DamageSource causeMobProjectileDamage(Entity source, Entity indirectEntityIn) {
        return new BaseProjectileDamageSource("mob", source, indirectEntityIn).setProjectile();
    }

    public static DamageSource makeMobProjectileDamage(DamageSource damageSource) {
        return new BaseProjectileDamageSource(damageSource.damageType, damageSource.getImmediateSource(), damageSource.getTrueSource()).setProjectile();
    }

    /**
     *
     * @param target Entity being damage
     * @param attacker Entity dealing damage
     * @param vanillaSource Damage Source with piercing properties
     * @param damageAmount Vanilla Damage
     * @param pierceDamage Piercing Damage already reduced by Shielding
     * @return
     */
    public static void rehandleLycanitesPierce(Entity target, Entity attacker, DamageSource vanillaSource, float damageAmount, double pierceDamage) {
        if(attacker instanceof BaseCreatureEntity)
            handlePierceAttackMob(target, (BaseCreatureEntity) attacker, vanillaSource, damageAmount, pierceDamage);
        if(attacker instanceof BaseProjectileEntity)
            handlePierceAttackThrown(target, (BaseProjectileEntity) attacker, vanillaSource, damageAmount, pierceDamage);
    }

    private static boolean handlePierceAttack(Entity target, DamageSource nonPiercingSource, float damageAmount, float pierceAmount) {
        if(nonPiercingSource instanceof IDamageSource_UnsetPropertiesMixin) {
            IDamageSource_UnsetPropertiesMixin settable = (IDamageSource_UnsetPropertiesMixin) nonPiercingSource;

            // No preemptive, entirely pierce
            if(pierceAmount >= damageAmount) {
                nonPiercingSource.setDamageBypassesArmor();
                nonPiercingSource.setDamageIsAbsolute();
            }
            else {
                // Do preemptive
                if(pierceAmount > 0) {
                    settable.lycanitesTweaks$unsetDamageBypassesArmor();
                    settable.lycanitesTweaks$unsetDamageIsAbsolute();
                    target.attackEntityFrom(nonPiercingSource, pierceAmount);
                    settable.lycanitesTweaks$unsetDamageBypassesArmor();
                    settable.lycanitesTweaks$unsetDamageIsAbsolute();
                }
                // No preemptive, just use vanilla
                else {
                    // Pass back to original
                }
            }
            return true;
        }
        return false;
    }

    private static void handlePierceAttackMob(Entity target, BaseCreatureEntity attacker, DamageSource vanillaSource, float damageAmount, double pierceDamage){
        float pierceAmount = (float) Math.min(pierceDamage, damageAmount);

        if(!handlePierceAttack(target, vanillaSource, damageAmount, pierceAmount)) {
            // No preemptive, entirely pierce
            if(damageAmount <= pierceAmount) {
                vanillaSource.setDamageBypassesArmor();
                vanillaSource.setDamageIsAbsolute();
            }
            else {
                // Do preemptive
                if(pierceAmount > 0) {
                    DamageSource preemptiveSource = attacker.getDamageSource(null, false).setDamageBypassesArmor().setDamageIsAbsolute();
                    target.attackEntityFrom(preemptiveSource, pierceAmount);
                }
                // No preemptive, just use vanilla
                else {
                    // Pass back to original
                }
            }
        }
    }

    private static void handlePierceAttackThrown(Entity target, EntityThrowable projectile, DamageSource vanillaSource, float damageAmount, double pierceDamage){
        float pierceAmount = (float) Math.min(pierceDamage, damageAmount);

        if(!handlePierceAttack(target, vanillaSource, damageAmount, pierceAmount)) {
            // No preemptive, entirely pierce
            if(damageAmount <= pierceAmount) {
                vanillaSource.setDamageBypassesArmor();
                vanillaSource.setDamageIsAbsolute();
            }
            else {
                // Do preemptive
                if(pierceAmount > 0) {
                    DamageSource preemptiveSource = DamageSource.causeThrownDamage(projectile, projectile.getThrower()).setDamageBypassesArmor().setDamageIsAbsolute();
                    target.attackEntityFrom(preemptiveSource, pierceAmount);
                }
                // No preemptive, just use vanilla
                else {
                    // Pass back to original
                }
            }
        }
    }
}
