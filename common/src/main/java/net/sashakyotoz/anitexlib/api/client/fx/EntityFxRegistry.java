package net.sashakyotoz.anitexlib.api.client.fx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityFxRegistry {
    public static final double DEFAULT_MAX_DISTANCE = 160.0D;

    private static final Map<EntityType<?>, List<Registration>> BY_TYPE = new HashMap<>();
    private static final List<ClassRegistration> BY_CLASS = new ArrayList<>();

    public static <T extends Entity> void register(EntityType<T> type, EntityFxRenderer<? super T> renderer) {
        register(type, renderer, DEFAULT_MAX_DISTANCE);
    }

    public static <T extends Entity> void register(Class<T> type, EntityFxRenderer<? super T> renderer) {
        register(type, renderer, DEFAULT_MAX_DISTANCE);
    }

    public static synchronized <T extends Entity> void register(EntityType<T> type, EntityFxRenderer<? super T> renderer, double maxDistance) {
        BY_TYPE.computeIfAbsent(type, key -> new ArrayList<>()).add(new Registration(erase(renderer), maxDistance * maxDistance));
    }

    public static synchronized <T extends Entity> void register(Class<T> type, EntityFxRenderer<? super T> renderer, double maxDistance) {
        BY_CLASS.add(new ClassRegistration(type, new Registration(erase(renderer), maxDistance * maxDistance)));
    }

    @ApiStatus.Internal
    public static synchronized List<Registration> resolve(Entity entity) {
        List<Registration> byType = BY_TYPE.get(entity.getType());
        List<Registration> found = byType == null ? new ArrayList<>(2) : new ArrayList<>(byType);
        for (ClassRegistration registration : BY_CLASS) {
            if (registration.type().isInstance(entity)) {
                found.add(registration.registration());
            }
        }
        return found;
    }

    @SuppressWarnings("unchecked")
    private static EntityFxRenderer<Entity> erase(EntityFxRenderer<?> renderer) {
        return (EntityFxRenderer<Entity>) renderer;
    }

    @ApiStatus.Internal
    public record Registration(EntityFxRenderer<Entity> renderer, double maxDistanceSqr) {
    }

    private record ClassRegistration(Class<?> type, Registration registration) {
    }
}
