package me.andrew.ksyxls.mixin;

import me.andrew.ksyxls.HealthState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements HealthState {
    @Unique private boolean show;
    @Unique private float health;
    @Unique private float maxHealth;
    @Unique private float absorption;

    @Override
    public void ksyxls$set(boolean show, float health, float maxHealth, float absorption) {
        this.show = show;
        this.health = health;
        this.maxHealth = maxHealth;
        this.absorption = absorption;
    }

    @Override
    public boolean ksyxls$show() {
        return show;
    }

    @Override
    public float ksyxls$health() {
        return health;
    }

    @Override
    public float ksyxls$maxHealth() {
        return maxHealth;
    }

    @Override
    public float ksyxls$absorption() {
        return absorption;
    }
}
