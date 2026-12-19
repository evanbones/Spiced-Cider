package com.evandev.spicedcider.compat.vanillabackport;

import com.blackgear.vanillabackport.client.registries.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import com.blackgear.vanillabackport.client.level.particle.particleoptions.GeyserParticleOptions;
import com.blackgear.vanillabackport.client.registries.ModParticles;
import com.blackgear.vanillabackport.common.level.components.UseEffects;
import com.blackgear.vanillabackport.core.VanillaBackport;
import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

final class VanillaBackportBridge {

    static Item createLance(Tier tier, Item.Properties properties) {
        return new SpearItem(tier, 1.0F, 1.25F, 0.4F, 2.75F, 7.0F, 6.0F, 5.1F, 9.5F, 4.6F, properties);
    }

    static boolean modernLeashes() {
        return VanillaBackport.COMMON_CONFIG.hasModernLeashes.get();
    }

    static boolean canSprintWhileUsing(ItemStack stack) {
        return UseEffects.get(stack).canSprint();
    }

    static void spawnGeyser(Level level, double x, double y, double z, int waterBlocks) {
        GeyserTint.run(GeyserTint.CALCITE, () -> level.addParticle(new GeyserParticleOptions(ModParticles.GEYSER.get(), Math.max(1, waterBlocks)), x, y, z, 0.0, 0.0, 0.0));
    }

    static void spawnFirefly(Level level, double x, double y, double z) {
        level.addParticle(ModParticles.FIREFLY.get(), x, y, z, 0.0, 0.0, 0.0);
    }

    static void playFireflyIdle(Level level, BlockPos pos) {
        level.playLocalSound(pos, ModSoundEvents.FIREFLY_BUSH_IDLE.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
    }
}
