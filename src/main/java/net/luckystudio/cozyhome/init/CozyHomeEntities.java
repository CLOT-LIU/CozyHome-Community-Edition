package net.luckystudio.cozyhome.init;
import net.minecraft.core.registries.Registries;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CozyHomeEntities {
    private CozyHomeEntities() {}

    public static final DeferredRegister<EntityType<?>> REGISTRY =
            DeferredRegister.create(Registries.ENTITY_TYPE, CozyHomeMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT_ENTITY = REGISTRY.register("seat",
            () -> EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(1f, 1f)
                    .build(CozyHomeMod.MOD_ID + ":seat"));
}
