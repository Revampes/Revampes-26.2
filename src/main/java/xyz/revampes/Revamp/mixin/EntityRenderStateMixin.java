package xyz.revampes.Revamp.mixin;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import xyz.revampes.Revamp.interfaces.IEntityRenderState;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements IEntityRenderState {
    @Unique
    private Entity entity;

    @Override
    public Entity revampes$getEntity() {
        return entity;
    }

    @Override
    public void revampes$setEntity(Entity entity) {
        this.entity = entity;
    }
}

