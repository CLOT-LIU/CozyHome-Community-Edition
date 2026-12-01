package net.luckystudio.cozyhome.init;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CozyHomeEntities {
    private CozyHomeEntities() {}

    public static final DeferredRegister<EntityType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CozyHomeMod.MOD_ID);

    public static final RegistryObject<EntityType<SeatEntity>> SEAT_ENTITY = REGISTRY.register("seat",
            () -> EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(1f, 1f)
                    .build(CozyHomeMod.MOD_ID + ":seat"));
}
