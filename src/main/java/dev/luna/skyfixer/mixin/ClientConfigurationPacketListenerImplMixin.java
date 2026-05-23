package dev.luna.skyfixer.mixin;

import dev.luna.skyfixer.FixSkyColor;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConfigurationPacketListenerImpl.class)
public abstract class ClientConfigurationPacketListenerImplMixin {
    @Inject(method = "handleRegistryData", at = @At("HEAD"))
    private void migrateLegacyBiomeSkyColor(ClientboundRegistryDataPacket packet, CallbackInfo ci) {
        FixSkyColor.migrateLegacyBiomeSkyColor(packet);
    }
}
