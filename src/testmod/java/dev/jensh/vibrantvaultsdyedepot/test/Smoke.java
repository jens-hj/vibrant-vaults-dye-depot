package dev.jensh.vibrantvaultsdyedepot.test;

import com.ninni.dye_depot.registry.DDDyes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

final class Smoke {
    static void register() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            try {
                check(mc);
                Path out = Path.of(System.getProperty("vibrantvaultsdyedepot.smoke"));
                Files.createDirectories(out);
                Files.writeString(out.resolve("result.txt"), "Passed 160 block and item models, 1136 sprites, 16 unique palettes");
            } catch (Throwable failure) {
                failure.printStackTrace();
            } finally {
                mc.stop();
            }
        });
    }

    private static void check(Minecraft mc) {
        var missing = mc.getModelManager().getMissingModel();
        var atlas = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
        var colors = new HashSet<Integer>();
        for (DDDyes dye : DDDyes.values()) {
            String name = dye.getName();
            for (String family : VaultTests.FAMILIES) {
                var id = VaultTests.vault(name + "_" + family);
                var block = BuiltInRegistries.BLOCK.get(id);
                if (!I18n.exists(block.getDescriptionId())) throw new AssertionError("Missing name " + id);
                if (mc.getItemRenderer().getItemModelShaper().getItemModel(block.asItem()) == missing)
                    throw new AssertionError("Missing item model " + id);
                for (var state : block.getStateDefinition().getPossibleStates()) {
                    if (mc.getBlockRenderer().getBlockModel(state) == missing)
                        throw new AssertionError("Missing state " + state);
                }
            }
            long count = atlas.getTextures().keySet().stream().filter(key ->
                key.getNamespace().equals("create_vibrant_vaults") && key.getPath().contains("/" + name + "/")).count();
            if (count != 71) throw new AssertionError(name + " has " + count + " sprites");
            var id = VaultTests.vault("block/item_vault/" + name + "/vault_front_small");
            var sprite = atlas.getSprite(id).contents();
            colors.add(Arrays.hashCode(sprite.getOriginalImage().getPixelsRGBA()));
        }
        if (colors.size() != 16) throw new AssertionError("Only " + colors.size() + " distinct colors");
    }
}
