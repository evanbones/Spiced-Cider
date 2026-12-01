package com.evandev.spicedcider.compat.wherewindsblow;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FoliageShaderTime {
    private static final Pattern TEMPO = Pattern.compile("t \\* ([0-9.]+) \\* tempoDrift");
    private static final String RIPPLE = "t * 3.6 * (1.0 + phaseDrift * 0.035)";
    private static final String LOCAL_PHASE = "float localPhase = plantWind * ((gustSeed - 0.5) * 1.7 + (bladeSeed - 0.5) * 0.16);";
    private static final String GUST_SEED = "float gustSeed = wwb_grass_variation_seed(gustCell, vec2(127.1, 311.7));";
    private static final String OFFSET = "position.xz += dir * strength;";
    private static final String LANTERN_CHAIN_SHIFT = "position += chainEndOffset * markerStrength;\n    position += rotated - local;";
    private static final String LANTERN_LEAN = "vec3 rotated = wwb_rotate_around_axis(local, axis, bodyAngle * markerStrength);";
    private static final String WALL_CLAMPED_OFFSET = """
            vec2 wwbOffset = dir * strength;
            vec2 wwbCell = fract(_vert_position.xz);
            if (abs(wwbCell.y - 0.5) > 0.488) {
                if (abs(wwbCell.x - 0.05) < 0.02) wwbOffset.x = max(wwbOffset.x, 0.01 - wwbCell.x);
                else if (abs(wwbCell.x - 0.95) < 0.02) wwbOffset.x = min(wwbOffset.x, 0.99 - wwbCell.x);
            }
            if (abs(wwbCell.x - 0.5) > 0.488) {
                if (abs(wwbCell.y - 0.05) < 0.02) wwbOffset.y = max(wwbOffset.y, 0.01 - wwbCell.y);
                else if (abs(wwbCell.y - 0.95) < 0.02) wwbOffset.y = min(wwbOffset.y, 0.99 - wwbCell.y);
            }
            position.xz += wwbOffset;""";

    public static String bound(String source) {
        if (source == null) {
            return null;
        }
        String fixed = TEMPO.matcher(source).replaceAll(m -> Matcher.quoteReplacement(
                "(t * " + m.group(1) + " + (tempoDrift / localTempo - 1.0) * " + m.group(1) + " * 11.1)"));
        if (fixed.contains("_vert_position")) {
            fixed = fixed.replace(OFFSET, WALL_CLAMPED_OFFSET);
        }
        return fixed.replace(LANTERN_CHAIN_SHIFT, "position += rotated - local;")
                .replace(LANTERN_LEAN, "vec3 rotated = wwb_rotate_around_axis(local, axis, bodyAngle * markerStrength * sin(t * 2.4 + phase * 3.1));")
                .replace(RIPPLE, "(t * 3.6 + phaseDrift * 1.2)")
                .replace(LOCAL_PHASE, "float localPhase = plantWind * ((gustSeed - 0.5) * 0.35 + (bladeSeed - 0.5) * 0.16);")
                .replace(GUST_SEED, "float gustSeed = wwb_foliage_value_noise(motionPosition * 0.58, vec2(127.1, 311.7));");
    }
}
