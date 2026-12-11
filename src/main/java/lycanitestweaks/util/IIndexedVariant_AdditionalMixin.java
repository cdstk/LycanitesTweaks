package lycanitestweaks.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lycanitesmobs.LycanitesMobs;
import com.lycanitesmobs.core.info.projectile.ProjectileInfo;
import com.lycanitesmobs.core.info.projectile.behaviours.ProjectileBehaviour;
import lycanitestweaks.LycanitesTweaks;
import lycanitestweaks.info.projectile.behaviours.base.AdditionalProjectileBehaviour;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public interface IIndexedVariant_AdditionalMixin {

    String RANGED_OVERRIDE_SIMPLE = LycanitesTweaks.MODID + ":attackRangedSimpleOverride";
    String RANGED_OVERRIDE_FULL = LycanitesTweaks.MODID + ":attackRangedFullOverride";
    String RANGED_BEHAVIORS_JSON = LycanitesTweaks.MODID + ":attackRangedBehaviours";

    @Nullable
    String lycanitesTweaks$getAttackRangedSimpleOverride();
    @Nullable
    List<ProjectileBehaviour> lycanitesTweaks$getProjectileBehaviours();

    @Nullable
    ProjectileInfo lycanitesTweaks$getAttackRangedFullOverride(String replacingName);
    @Nullable
    ProjectileInfo lycanitesTweaks$createAttackRangedFullOverride(ProjectileInfo baseInfo);

    @Nullable
    static String readAttackRangedOverride(JsonObject json) {
        return json.has(RANGED_OVERRIDE_SIMPLE) ? json.get(RANGED_OVERRIDE_SIMPLE).getAsString() : null;
    }

    @Nullable
    static JsonObject readProjectileInfo(JsonObject json) {
        return json.has(RANGED_OVERRIDE_FULL) ? json.get(RANGED_OVERRIDE_FULL).getAsJsonObject() : null;
    }

    @Nonnull
    static List<ProjectileBehaviour> readProjectileBehaviours(JsonObject json) {
        List<ProjectileBehaviour> behaviours = new ArrayList<>();

        if(json.has(RANGED_BEHAVIORS_JSON)) {
            JsonArray jsonArray = json.get(RANGED_BEHAVIORS_JSON).getAsJsonArray();
            for (JsonElement jsonElement : jsonArray) {
                JsonObject behaviorJson = jsonElement.getAsJsonObject();
                ProjectileBehaviour projectileBehaviour = ProjectileBehaviour.createFromJSON(behaviorJson);
                if(projectileBehaviour == null) projectileBehaviour = AdditionalProjectileBehaviour.createFromJSON(behaviorJson);

                if (projectileBehaviour != null) {
                    behaviours.add(projectileBehaviour);
                } else {
                    LycanitesMobs.logWarning("", "Unable to load Projectile Behaviour: " + behaviorJson.get("type").getAsString());
                }
            }
        }

        return behaviours;
    }
}
