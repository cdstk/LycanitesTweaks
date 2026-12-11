package lycanitestweaks.info.projectile.behaviours;

import com.google.gson.JsonObject;
import com.lycanitesmobs.core.entity.BaseProjectileEntity;
import com.lycanitesmobs.core.helpers.JSONHelper;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ProjectileBehaviourTriggerPotions extends ProjectileBehaviour {

    private final Set<Potion> effectsList = new HashSet<>();
    private boolean effectsWhitelist = false;
    private boolean ignoreIframes = false;

    private boolean positive = false;
    private boolean negative = true;
    private float chance = 1.0F;

    public ProjectileBehaviourTriggerPotions() {}

    public ProjectileBehaviourTriggerPotions(Collection<Potion> effectsList, boolean isWhitelist, boolean ignoreIframes, boolean positive, boolean negative, float chance) {
        this.effectsList.addAll(effectsList);
        this.effectsWhitelist = isWhitelist;
        this.ignoreIframes = ignoreIframes;

        this.positive = positive;
        this.negative = negative;
        this.chance = chance;
    }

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
    public boolean canDamage(BaseProjectileEntity projectile, World world, EntityLivingBase target, boolean canDamage) {
        if(this.ignoreIframes) {
            this.onProjectileDamage(projectile, world, target, 0.0F);
        }
        return super.canDamage(projectile, world, target, canDamage);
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
