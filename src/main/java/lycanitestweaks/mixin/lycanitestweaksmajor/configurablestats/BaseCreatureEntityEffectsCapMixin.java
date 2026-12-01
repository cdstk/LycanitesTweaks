package lycanitestweaks.mixin.lycanitestweaksmajor.configurablestats;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.info.ElementInfo;
import lycanitestweaks.handlers.ForgeConfigHandler;
import lycanitestweaks.handlers.ForgeConfigProvider;
import lycanitestweaks.util.LycanitesEntityUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(BaseCreatureEntity.class)
public abstract class BaseCreatureEntityEffectsCapMixin extends EntityLivingBase{

    @Unique
    private static final ResourceLocation lycanitesTweaks$ABSORPTION = new ResourceLocation("absorption");
    @Unique
    private static final DataParameter<Float> AMPLIFIED_ABSORPTION = EntityDataManager.createKey(BaseCreatureEntity.class, DataSerializers.FLOAT);
    @Unique
    private float lycanitesTweaks$totalOverCapAbsoption = 0F;

    @Shadow(remap = false) public abstract float getFloatFromDataManager(DataParameter<Float> key);

    public BaseCreatureEntityEffectsCapMixin(World worldIn) {
        super(worldIn);
    }


    @Inject(
            method = "entityInit",
            at = @At("TAIL")
    )
    public void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_entityInitAmplifiedAbsorption(CallbackInfo ci){
        this.dataManager.register(AMPLIFIED_ABSORPTION, 0.0F);
    }

    @WrapMethod(
            method = "applyDynamicAttributes",
            remap = false
    )
    private void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_applyDynamicAttributesAmplifiedAbsorption(Operation<Void> original){
        this.lycanitesTweaks$totalOverCapAbsoption = 0F;
        original.call();
        if(this.lycanitesTweaks$totalOverCapAbsoption > 0F && !this.getEntityWorld().isRemote) {
            // This gets called multiple times, so try not to stack
            // TODO Find all calls and make sure they are reasonable
            // TODO Is there any mod that adds arbitrary Absorption to non players?
            this.setAbsorptionAmount(0F);
            Potion absorptionPotion = ForgeRegistries.POTIONS.getValue(lycanitesTweaks$ABSORPTION);
            if(absorptionPotion != null) {
                PotionEffect potionEffect = this.getActivePotionEffect(absorptionPotion);
                if(potionEffect != null) {
                    this.onChangedPotionEffect(potionEffect, true);
                }
            }
            this.setAbsorptionAmount(this.getAbsorptionAmount() + this.lycanitesTweaks$totalOverCapAbsoption);
            this.dataManager.set(AMPLIFIED_ABSORPTION, this.lycanitesTweaks$totalOverCapAbsoption);
            this.setAlwaysRenderNameTag(true);
        }
    }

    @ModifyReceiver(
            method = "applyDynamicAttributes",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;setBaseValue(D)V")
    )
    private IAttributeInstance lycanitesTweaks_lycanitesMobsBaseCreatureEntity_applyDynamicAttributesOverCapToAbsorption(IAttributeInstance instance, double baseValue){
        // TODO Replace with a mechanic bc I don't want to chase other configs to modifier attr caps
        if(instance instanceof ModifiableAttributeInstance && ForgeConfigHandler.majorFeaturesConfig.creatureStatsConfig.overMaxStatAbsorption) {
            ModifiableAttributeInstance attributeInstance = (ModifiableAttributeInstance) instance;
            if(attributeInstance.getAttribute() instanceof RangedAttribute) {
                RangedAttribute rangedAttribute = (RangedAttribute) attributeInstance.getAttribute();
                double clampedValue = rangedAttribute.clampValue(baseValue);
                if(clampedValue < baseValue) {
                    this.lycanitesTweaks$totalOverCapAbsoption += (float) (baseValue - clampedValue);
                }
            }
        }
        return instance;
    }

    @ModifyReturnValue(
            method = "getFullName",
            at = @At("RETURN"),
            remap = false
    )
    private String lycanitesTweaks_lycanitesMobsBaseCreatureEntity_getFullNameAmplifiedAbsorption(String name){
        if(this.getFloatFromDataManager(AMPLIFIED_ABSORPTION) > 0F) {
            name = new TextComponentTranslation("generator.amplified").getFormattedText() + " " +  name;
        }
        return name;
    }

    @WrapWithCondition(
            method = "applyBuffs",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/ElementInfo;buffEntity(Lnet/minecraft/entity/EntityLivingBase;II)V"),
            remap = false
    )
    public boolean lycanitesTweaks_lycanitesMobsBaseCreatureEntity_applyBuffsBlacklisted(ElementInfo elementInfo, EntityLivingBase targetEntity, int duration, int amplifier){
        return !ForgeConfigProvider.getElementsApplyBuffBlacklist().contains(elementInfo.name);
    }

    @ModifyArgs(
            method = "applyBuffs",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/ElementInfo;buffEntity(Lnet/minecraft/entity/EntityLivingBase;II)V"),
            remap = false
    )
    public void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_applyBuffsLevelLimit(Args args, @Local(argsOnly = true, ordinal = 0)int duration, @Local(argsOnly = true, ordinal = 1) int amplifier, @Local ElementInfo element){
        if(ForgeConfigProvider.getLevelLimitedElementBuffs().containsKey(element.name)){
            args.set(1,
                    LycanitesEntityUtil.getEffectDurationLevelLimited(
                            (BaseCreatureEntity)(Object)this,
                            duration,
                            ForgeConfigProvider.getLevelLimitedElementBuffs().get(element.name)));
            args.set(2,
                    LycanitesEntityUtil.getEffectAmplifierLevelLimited(
                            (BaseCreatureEntity)(Object)this,
                            amplifier,
                            ForgeConfigProvider.getLevelLimitedElementBuffs().get(element.name)));
        }
    }

    @ModifyArgs(
            method = "applyDebuffs",
            at = @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/info/ElementInfo;debuffEntity(Lnet/minecraft/entity/EntityLivingBase;II)V"),
            remap = false
    )
    public void lycanitesTweaks_lycanitesMobsBaseCreatureEntity_applyDebuffsLevelLimit(Args args, @Local(argsOnly = true, ordinal = 0)int duration, @Local(argsOnly = true, ordinal = 1) int amplifier, @Local ElementInfo element){
        if(ForgeConfigProvider.getLevelLimitedElementDebuffs().containsKey(element.name)){
            args.set(1,
                    LycanitesEntityUtil.getEffectDurationLevelLimited(
                            (BaseCreatureEntity)(Object)this,
                            duration,
                            ForgeConfigProvider.getLevelLimitedElementDebuffs().get(element.name)));
            args.set(2,
                    LycanitesEntityUtil.getEffectAmplifierLevelLimited(
                            (BaseCreatureEntity)(Object)this,
                            amplifier,
                            ForgeConfigProvider.getLevelLimitedElementDebuffs().get(element.name)));
        }
    }
}
