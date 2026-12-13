package com.evandev.spicedcider.compat.beams;

import com.evandev.spicedcider.SpicedCider;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class StoneBeams {
    public record Entry(String name, ResourceLocation stone, ResourceLocation texture) {
        public String woodType() {
            return SpicedCider.MOD_ID + ":" + this.name;
        }

        public String itemId() {
            return this.name + "_beam";
        }
    }

    public static List<Entry> load() {
        List<Entry> entries = new ArrayList<>();
        try (InputStream in = StoneBeams.class.getResourceAsStream("/spicedcider/stone_beams.json")) {
            if (in == null) return entries;
            JsonArray array = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();
                ResourceLocation stone = ResourceLocation.parse(object.get("stone").getAsString());
                String mod = object.has("mod") ? object.get("mod").getAsString() : stone.getNamespace();
                if (!ModList.get().isLoaded(mod)) continue;
                entries.add(new Entry(object.get("name").getAsString(), stone, ResourceLocation.parse(object.get("texture").getAsString())));
            }
        } catch (Exception exception) {
            SpicedCider.LOGGER.error("Failed to read stone_beams.json", exception);
        }
        return entries;
    }
}
