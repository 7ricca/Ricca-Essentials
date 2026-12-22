package dev.ricca.mixin;

import dev.ricca.Config;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemScaleMixin {
    private static final String RENDER = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;"
            + "Lnet/minecraft/client/render/state/CameraRenderState;)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void ricca$push(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
                            CameraRenderState camera, CallbackInfo ci) {
        float s = Config.INSTANCE.dropScale;
        matrices.push();
        matrices.scale(s, s, s);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void ricca$pop(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
                           CameraRenderState camera, CallbackInfo ci) {
        matrices.pop();
    }
}
