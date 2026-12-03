package com.evandev.spicedcider.client.windfx.shader.sodium;

import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniform;
import org.lwjgl.opengl.GL20C;

public class GlUniformFloat4Array extends GlUniform<float[]> {

    public GlUniformFloat4Array(int index) {
        super(index);
    }

    @Override
    public void set(float[] value) {
        GL20C.glUniform4fv(this.index, value);
    }
}
