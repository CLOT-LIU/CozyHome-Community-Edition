package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CozyHomeSounds {
    private CozyHomeSounds() {}

    public static final DeferredRegister<SoundEvent> REGISTRY =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CozyHomeMod.MOD_ID);

    public static final RegistryObject<SoundEvent> LAMP_TOGGLE = register("lamp_toggle");
    public static final RegistryObject<SoundEvent> FIREPLACE_LOOP = register("fireplace_loop");
    public static final RegistryObject<SoundEvent> GRANDFATHER_CLOCK_TICK = register("grandfather_clock_tick");
    public static final RegistryObject<SoundEvent> GRANDFATHER_CLOCK_MIDNIGHT = register("grandfather_clock_midnight");
    public static final RegistryObject<SoundEvent> LIGHT_WATER_FLOW = register("light_water_flow");
    public static final RegistryObject<SoundEvent> SPLASH = register("splash");
    public static final RegistryObject<SoundEvent> SINK_TOGGLE = register("sink_toggle");
    public static final RegistryObject<SoundEvent> RUNNING_WATER = register("running_water");

    private static RegistryObject<SoundEvent> register(String name) {
        return REGISTRY.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(CozyHomeMod.MOD_ID, name)));
    }
}
