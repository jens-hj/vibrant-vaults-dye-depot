package dev.jensh.vibrantvaultsdyedepot;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.ninni.dye_depot.registry.DDDyes;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.FastColor.ARGB32;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

@EventBusSubscriber(modid = VaultDyes.ID, value = Dist.CLIENT)
public record VaultSprites(List<String> templates) implements SpriteSource {
    private static final SpriteSourceType TYPE = new SpriteSourceType(Codec.STRING.listOf()
        .fieldOf("templates").xmap(VaultSprites::new, VaultSprites::templates));

    @SubscribeEvent
    public static void register(RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(VaultDyes.ID, "recolor"), TYPE);
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        for (String path : templates) {
            ResourceLocation white = ResourceLocation.fromNamespaceAndPath("create_vibrant_vaults", path);
            ResourceLocation black = white.withPath(path.replace("/white/", "/black/"));
            try (NativeImage light = read(resources, white); NativeImage dark = read(resources, black)) {
                int width = light.getWidth();
                int height = light.getHeight();
                int[] pixels = light.getPixelsRGBA();
                // Comparing the two colors preserves hardware, eyes and indicator lights.
                int[] mask = dark.getWidth() == width && dark.getHeight() == height
                    ? dark.getPixelsRGBA() : null;
                for (DDDyes dye : DDDyes.values()) {
                    ResourceLocation id = white.withPath(path.replace("/white/", "/" + dye.getName() + "/"));
                    if (resources.getResource(TEXTURE_ID_CONVERTER.idToFile(id)).isPresent()) continue;
                    int tint = ABGR32.fromArgb32(ARGB32.opaque(dye.getColor()));
                    output.add(id, loader -> {
                        NativeImage result = new NativeImage(width, height, false);
                        for (int i = 0; i < pixels.length; i++) {
                            int color = pixels[i];
                            if (mask == null || color != mask[i]) color = ARGB32.multiply(color, tint);
                            result.setPixelRGBA(i % width, i / width, color);
                        }
                        return new SpriteContents(id, new FrameSize(width, height), result, ResourceMetadata.EMPTY);
                    });
                }
            } catch (IOException e) {
                com.mojang.logging.LogUtils.getLogger().warn("Could not load vault template {}", path, e);
            }
        }
    }

    private static NativeImage read(ResourceManager resources, ResourceLocation id) throws IOException {
        try (InputStream stream = resources.open(TEXTURE_ID_CONVERTER.idToFile(id))) {
            return NativeImage.read(stream);
        }
    }
}
