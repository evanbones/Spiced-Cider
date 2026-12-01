package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class WolfCreeperEvents {

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof PathfinderMob mob)) return;
        if (!(mob instanceof OwnableEntity) || mob instanceof Cat) return;
        if (mob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof CreeperAvoidGoal)) return;
        mob.goalSelector.addGoal(3, new CreeperAvoidGoal(mob));
    }

    private static class CreeperAvoidGoal extends AvoidEntityGoal<Creeper> {
        private final PathfinderMob pet;

        CreeperAvoidGoal(PathfinderMob pet) {
            super(pet, Creeper.class, 8.0F, 1.2, 1.5);
            this.pet = pet;
        }

        @Override
        public boolean canUse() {
            return ((OwnableEntity) this.pet).getOwnerUUID() != null
                    && !(this.pet instanceof TamableAnimal tamable && tamable.isOrderedToSit())
                    && !this.pet.isVehicle()
                    && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.petsAvoidCreepers, false)
                    && super.canUse();
        }
    }
}
