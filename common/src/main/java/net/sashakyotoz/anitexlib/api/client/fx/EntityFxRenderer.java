package net.sashakyotoz.anitexlib.api.client.fx;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface EntityFxRenderer<T extends Entity> {
    void render(FxContext context, T entity);
}
