package lycanitestweaks.util;

public interface IBaseCreatureEntity_AnimatedGoalMixin {

    int lycanitesTweaks$getServerForceGoalTime();
    void lycanitesTweaks$updateClientForceGoalTime(int abilityTime);
    void lycanitesTweaks$setForceGoalCooldown(int cooldown);
}
