package dev.luna.skyfixer;

import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;

public final class FixSkyColor {
    private static final String SKY_COLOR_ATTRIBUTE = "minecraft:visual/sky_color";
    private static final String ATTRIBUTES = "attributes";
    private static final String EFFECTS = "effects";
    private static final String LEGACY_SKY_COLOR = "sky_color";

    private FixSkyColor() {
    }

    public static void migrateLegacyBiomeSkyColor(ClientboundRegistryDataPacket packet) {
        if (packet.registry() != Registries.BIOME) {
            return;
        }

        packet.entries().forEach(FixSkyColor::migrateEntry);
    }

    private static void migrateEntry(RegistrySynchronization.PackedRegistryEntry entry) {
        if (entry.data().isEmpty() || !(entry.data().get() instanceof CompoundTag data)) {
            return;
        }

        if (!(data.get(EFFECTS) instanceof CompoundTag effects)) {
            return;
        }

        Tag legacySkyColor = effects.get(LEGACY_SKY_COLOR);
        if (legacySkyColor == null) {
            return;
        }

        CompoundTag attributes;
        if (data.get(ATTRIBUTES) instanceof CompoundTag existingAttributes) {
            attributes = existingAttributes;
        } else {
            attributes = new CompoundTag();
            data.put(ATTRIBUTES, attributes);
        }

        if (!attributes.contains(SKY_COLOR_ATTRIBUTE)) {
            attributes.put(SKY_COLOR_ATTRIBUTE, legacySkyColor.copy());
        }
    }
}
