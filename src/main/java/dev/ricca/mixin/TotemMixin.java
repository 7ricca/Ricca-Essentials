package dev.ricca.mixin;

import dev.ricca.Config;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class TotemMixin {
    @Inject(method = "renderFloatingItem", at = @At("HEAD"))
    private void ricca$push(MatrixStack matrices, float tickProgress, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        float s = Config.INSTANCE.totemScale;
        matrices.push();
        matrices.scale(s, s, 1f);
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void ricca$pop(MatrixStack matrices, float tickProgress, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        matrices.pop();
    }
}
