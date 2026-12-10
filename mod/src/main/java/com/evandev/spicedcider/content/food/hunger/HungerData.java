package com.evandev.spicedcider.content.food.hunger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class HungerData {
    public static final Codec<HungerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("pips").forGetter(data -> data.pips),
            Codec.INT.optionalFieldOf("adrenaline", 0).forGetter(data -> data.adrenaline),
            Codec.BOOL.optionalFieldOf("feeding", false).forGetter(data -> data.feeding)
    ).apply(instance, HungerData::new));

    public float pips;
    public int adrenaline;
    public boolean feeding;
    public int healTimer;
    public int scratchTimer;
    public int lastStamina = -1;
    public boolean initialized;
    public float syncedPips = -1;
    public int syncedAdrenaline = -1;
    public boolean syncedFeeding;

    public HungerData() {
    }

    private HungerData(float pips, int adrenaline, boolean feeding) {
        this.pips = pips;
        this.adrenaline = adrenaline;
        this.feeding = feeding;
        this.initialized = true;
    }
}
