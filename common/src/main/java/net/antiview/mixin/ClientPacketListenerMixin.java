package net.antiview.mixin;

import net.antiview.AntiViewClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Catches /antiview so it is handled by the mod and never sent to the server. */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void antiview$command(String command, CallbackInfo ci) {
        if (AntiViewClient.command(command)) ci.cancel();
    }
}
