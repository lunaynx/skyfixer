package dev.luna.skyfixer;

import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import net.minecraft.resources.Identifier;

public final class FixSkyColor {
    private static final Identifier FOG_COLOR_ATTRIBUTE = Identifier.withDefaultNamespace("visual/fog_color");
    private static final Identifier SKY_COLOR_ATTRIBUTE = Identifier.withDefaultNamespace("visual/sky_color");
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
        Identifier attribute
    ) {
        if (legacyColor != null && !containsAttribute(attributes, attribute)) {
            attributes.put(attribute.toString(), legacyColor.copy());
        }
    }

    private static boolean containsAttribute(CompoundTag attributes, Identifier attribute) {
        if (attributes.contains(attribute.toString())) {
            return true;
        }

        for (String key : attributes.keySet()) {
            Identifier keyId = Identifier.tryParse(key);
            if (attribute.equals(keyId)) {
                return true;
            }
        }

        return false;
    }
}
