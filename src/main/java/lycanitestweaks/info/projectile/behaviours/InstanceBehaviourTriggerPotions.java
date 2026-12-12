package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.helpers.JSONHelper;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class InstanceBehaviourTriggerPotions extends AdditionalProjectileBehaviour {

    private final Set<Potion> effectsList = new HashSet<>();
    private boolean effectsWhitelist = false;

    private boolean positive = false;
    private boolean negative = true;
    private float chance = 1.0F;

    @Override
    public void loadFromJSON(JsonObject json) {
        if(json.has("effects")){
            effectsList.clear();
            for(String effectName : JSONHelper.getJsonStrings(json.get("effects").getAsJsonArray())){
                Potion effect = GameRegistry.findRegistry(Potion.class).getValue(new ResourceLocation(effectName));
                if(effect != null) {
                    effectsList.add(effect);
                }
            }
        }
        if(json.has("effectsWhitelist")){
            this.effectsWhitelist = json.get("effectsWhitelist").getAsBoolean();
        }
        if(json.has("triggerPositive")){
            this.positive = json.get("triggerPositive").getAsBoolean();
        }
        if(json.has("triggerNegative")){
            this.negative = json.get("triggerNegative").getAsBoolean();
        }
        if(json.has("chance")){
            this.chance = json.get("chance").getAsFloat();
        }
    }

    @Override
    public void onProjectileDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, float damage) {
        if(projectile.getThrower() == null || target == null || world.isRemote) {
            return;
        }

        List<PotionEffect> toTrigger = new ArrayList<>();

        if(world.rand.nextFloat() < this.chance) {
            List<PotionEffect> badEffects = new ArrayList<>();
            List<PotionEffect> goodEffects = new ArrayList<>();
            for (PotionEffect effect : target.getActivePotionEffects()) {
                if (effect.getPotion().isBadEffect()) {
                    if(this.negative) badEffects.add(effect);
                }
                else {
                    if(this.positive) goodEffects.add(effect);
                }
            }

            toTrigger.addAll(badEffects.stream().filter(potionEffect -> {
                        boolean match = this.effectsList.contains(potionEffect.getPotion());
                        return match == this.effectsWhitelist;
                    })
                    .collect(Collectors.toList())
            );
            toTrigger.addAll(goodEffects.stream().filter(potionEffect -> {
                        boolean match = this.effectsList.contains(potionEffect.getPotion());
                        return match == this.effectsWhitelist;
                    })
                    .collect(Collectors.toList())
            );
        }

        toTrigger.forEach((effect) -> effect.performEffect(target));
    }
}
