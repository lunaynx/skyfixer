package dev.luna.skyfixer;

import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;

public final class FixSkyColor {
    private static final String FOG_COLOR_ATTRIBUTE = "minecraft:visual/fog_color";
    private static final String SKY_COLOR_ATTRIBUTE = "minecraft:visual/sky_color";
    private static final String ATTRIBUTES = "attributes";
    private static final String EFFECTS = "effects";
    private static final String LEGACY_FOG_COLOR = "fog_color";
    private static final String LEGACY_SKY_COLOR = "sky_color";

    private FixSkyColor() {
    }

    public static void migrateLegacyBiomeColors(ClientboundRegistryDataPacket packet) {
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

        Tag legacyFogColor = effects.get(LEGACY_FOG_COLOR);
        Tag legacySkyColor = effects.get(LEGACY_SKY_COLOR);
        if (legacyFogColor == null && legacySkyColor == null) {
            return;
        }

        CompoundTag attributes;
        if (data.get(ATTRIBUTES) instanceof CompoundTag existingAttributes) {
            attributes = existingAttributes;
        } else {
            attributes = new CompoundTag();
            data.put(ATTRIBUTES, attributes);
        }

        migrateLegacyColor(attributes, legacyFogColor, FOG_COLOR_ATTRIBUTE);
        migrateLegacyColor(attributes, legacySkyColor, SKY_COLOR_ATTRIBUTE);
    }

    private static void migrateLegacyColor(
        CompoundTag attributes,
        Tag legacyColor,
        String attribute
    ) {
        if (legacyColor != null && !attributes.contains(attribute)) {
            attributes.put(attribute, legacyColor.copy());
        }
    }
}
