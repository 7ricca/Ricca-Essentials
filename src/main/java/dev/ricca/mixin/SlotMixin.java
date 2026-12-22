package dev.ricca.mixin;

import dev.ricca.Config;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class SlotMixin {
    @Shadow @Final protected ScreenHandler handler;

    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void ricca$click(Slot slot, int slotId, int button, SlotActionType type, CallbackInfo ci) {
        boolean thrown = type == SlotActionType.THROW && slot != null && Config.isProtected(slot.getStack());
        boolean outside = slotId == -999 && type == SlotActionType.PICKUP && Config.isProtected(handler.getCursorStack());
        if (thrown || outside) ci.cancel();
    }
}
