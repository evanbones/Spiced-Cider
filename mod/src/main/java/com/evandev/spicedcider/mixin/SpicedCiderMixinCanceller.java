package com.evandev.spicedcider.mixin;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

import java.util.List;
import java.util.Set;

public class SpicedCiderMixinCanceller implements MixinCanceller {

    private static final Set<String> VANILLA_BACKPORT_MUSIC_MIXINS = Set.of(
            "com.blackgear.vanillabackport.core.mixin.client.music_toast.MusicManagerMixin",
            "com.blackgear.vanillabackport.core.mixin.client.music_toast.PauseScreenMixin",
            "com.blackgear.vanillabackport.core.mixin.client.music_toast.ToastComponentMixin",
            "com.blackgear.vanillabackport.core.mixin.client.music_on_pause.MinecraftMixin",
            "com.blackgear.vanillabackport.core.mixin.client.game_options.SoundOptionsScreenMixin"
    );

    private static final Set<String> PERSONALITY_SNOW_GRAVITY_MIXINS = Set.of(
            "com.teamabnormals.personality.core.mixin.SnowLayerBlockMixin",
            "com.teamabnormals.personality.core.mixin.FallingBlockMixin",
            "com.teamabnormals.personality.core.mixin.BlueprintFallingBlockEntityMixin"
    );

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {

        if ("io.wispforest.owo.mixin.ext.ItemStackMixin".equals(mixinClassName)
                || "io.wispforest.owo.mixin.ext.ComponentMapImplMixin".equals(mixinClassName)) {
            return true;
        }

        if ("tech.thatgravyboat.vanity.neoforge.mixin.geckolib.HumanoidArmorLayerMixin".equals(mixinClassName)) {
            return LoadingModList.get().getModFileById("geckolib") == null;
        }

        if (PERSONALITY_SNOW_GRAVITY_MIXINS.contains(mixinClassName)) {
            return LoadingModList.get().getModFileById("snowrealmagic") != null;
        }

        if ("net.mehvahdjukaar.smooth_animations.mixins.DrownedRendererMixin".equals(mixinClassName)) {
            return LoadingModList.get().getModFileById("upgrade_aquatic") != null;
        }

        if (VANILLA_BACKPORT_MUSIC_MIXINS.contains(mixinClassName)) {
            return LoadingModList.get().getModFileById("music_tweaks") != null;
        }

        if ("neoforge.fun.qu_an.minecraft.asyncparticles.client.mixin.compat.particlerain_create.MixinParticleSpawner".equals(mixinClassName)) {
            return versionAtMost("asyncparticles", "21.1.5.1-alpha.1") && versionAtLeast("particlerain", "4.0.5");
        }

        return false;
    }

    private static ArtifactVersion version(String modId) {
        ModFileInfo file = LoadingModList.get().getModFileById(modId);
        return file == null ? null : file.getMods().getFirst().getVersion();
    }

    private static boolean versionAtMost(String modId, String max) {
        ArtifactVersion version = version(modId);
        return version != null && version.compareTo(new DefaultArtifactVersion(max)) <= 0;
    }

    private static boolean versionAtLeast(String modId, String min) {
        ArtifactVersion version = version(modId);
        return version != null && version.compareTo(new DefaultArtifactVersion(min)) >= 0;
    }
}
