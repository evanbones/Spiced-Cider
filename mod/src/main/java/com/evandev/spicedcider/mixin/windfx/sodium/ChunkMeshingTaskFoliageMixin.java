package com.evandev.spicedcider.mixin.windfx.sodium;

import com.evandev.spicedcider.client.windfx.model.FoliageMeshing;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("sodium")
@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class ChunkMeshingTaskFoliageMixin {
    @WrapMethod(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;")
    private ChunkBuildOutput spicedcider$markMeshing(ChunkBuildContext context, CancellationToken token, Operation<ChunkBuildOutput> original) {
        FoliageMeshing.enter();
        try {
            return original.call(context, token);
        } finally {
            FoliageMeshing.exit();
        }
    }
}
