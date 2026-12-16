package net.luckystudio.cozyhome.init;
import net.minecraft.core.registries.Registries;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CozyHomeSounds {
    private CozyHomeSounds() {}

    public static final DeferredRegister<SoundEvent> REGISTRY =
            DeferredRegister.create(Registries.SOUND_EVENT, CozyHomeMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> LAMP_TOGGLE = register("lamp_toggle");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIREPLACE_LOOP = register("fireplace_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRANDFATHER_CLOCK_TICK = register("grandfather_clock_tick");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRANDFATHER_CLOCK_MIDNIGHT = register("grandfather_clock_midnight");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIGHT_WATER_FLOW = register("light_water_flow");
    public static final DeferredHolder<SoundEvent, SoundEvent> SPLASH = register("splash");
    public static final DeferredHolder<SoundEvent, SoundEvent> SINK_TOGGLE = register("sink_toggle");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNNING_WATER = register("running_water");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return REGISTRY.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, name)));
    }
}
