package me.andrew.ksyxls.mixin;

import me.andrew.ksyxls.HealthState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void ksyxls$update(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        boolean show = entity != Minecraft.getInstance().player
                && (!entity.isInvisible() || ksyxls$wearsArmor(entity));

        ((HealthState) state).ksyxls$set(show, entity.getHealth(), entity.getMaxHealth(), entity.getAbsorptionAmount());
    }

    @Unique
    private static boolean ksyxls$wearsArmor(Avatar entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ItemTags.HEAD_ARMOR)
                || entity.getItemBySlot(EquipmentSlot.CHEST).is(ItemTags.CHEST_ARMOR)
                || entity.getItemBySlot(EquipmentSlot.LEGS).is(ItemTags.LEG_ARMOR)
                || entity.getItemBySlot(EquipmentSlot.FEET).is(ItemTags.FOOT_ARMOR);
    }
}
