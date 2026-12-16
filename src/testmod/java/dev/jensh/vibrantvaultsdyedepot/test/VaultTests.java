package dev.jensh.vibrantvaultsdyedepot.test;

import com.ninni.dye_depot.registry.DDDyes;
import dev.jensh.vibrantvaultsdyedepot.VaultDyes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.zlt.create_vibrant_vaults.block.ModBlocks.VibrantVaultColor;

@GameTestHolder(VaultDyes.ID)
@PrefixGameTestTemplate(false)
public final class VaultTests {
    static final List<String> FAMILIES = List.of("item_vault", "shipping_container", "basic_shipping_container",
        "vertical_item_vault", "vertical_shipping_container", "vertical_basic_shipping_container",
        "packager", "package_frogport", "stock_link", "redstone_requester");

    static ResourceLocation vault(String name) {
        return ResourceLocation.fromNamespaceAndPath("create_vibrant_vaults", name);
    }

    private static ItemStack stack(String name) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(name));
        if (item == Items.AIR) throw new AssertionError("Missing item " + name);
        return new ItemStack(item);
    }

    private static void craft(GameTestHelper test, String result, ItemStack... ingredients) {
        var level = test.getLevel();
        var input = CraftingInput.of(ingredients.length, 1, List.of(ingredients));
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        test.assertTrue(match.isPresent(), "Missing recipe for " + result);
        var actual = match.get().value().assemble(input, level.registryAccess());
        test.assertTrue(ItemStack.matches(actual, stack(vault(result).toString())), result + " gave " + actual);
    }

    @GameTest(template = "empty")
    public static void allColors(GameTestHelper test) {
        test.assertTrue(DDDyes.values().length == 16 && VibrantVaultColor.BASE.ordinal() == 32, "Palette size");
        for (DDDyes dye : DDDyes.values()) {
            String prefix = dye.getName() + "_";
            var color = VibrantVaultColor.byName(dye.getName());
            test.assertTrue(color != VibrantVaultColor.BASE && VibrantVaultColor.byId(color.ordinal()) == color, prefix);
            for (String family : FAMILIES) {
                String name = prefix + family;
                ItemStack red = stack(vault("red_" + family).toString());
                ItemStack dyed = stack(vault(name).toString());
                craft(test, name, red, stack("dye_depot:" + prefix + "dye"));
                craft(test, "red_" + family, dyed, new ItemStack(Items.RED_DYE));
                if (family.startsWith("vertical_")) {
                    String horizontal = prefix + family.substring("vertical_".length());
                    craft(test, horizontal, dyed);
                    craft(test, name, stack(vault(horizontal).toString()));
                }
                var manager = test.getLevel().getRecipeManager();
                String wash = family.equals("package_frogport") ? "frogport" : family;
                var washing = manager.byKey(vault("splashing/" + wash + "_color_washing")).orElseThrow();
                test.assertTrue(washing.value().getIngredients().getFirst().test(dyed), "Washing " + name);
                if (family.endsWith("_vault") || family.endsWith("_container")) {
                    var cuts = manager.getRecipesFor(RecipeType.STONECUTTING, new SingleRecipeInput(dyed), test.getLevel());
                    long matching = cuts.stream().filter(cut -> cut.id().getNamespace().equals("create_vibrant_vaults"))
                        .filter(cut -> cut.id().getPath().startsWith("stonecutting/" + prefix)).count();
                    test.assertTrue(matching == 2, "Stonecutting " + name);
                }
                var block = BuiltInRegistries.BLOCK.get(vault(name));
                var pos = new BlockPos(1, 1, 1);
                test.setBlock(pos, block);
                var entity = test.getLevel().getBlockEntity(test.absolutePos(pos));
                test.assertTrue(entity != null && entity.getType().isValid(block.defaultBlockState()), name);
                test.destroyBlock(pos);
            }
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void vaultNetworks(GameTestHelper test) {
        BlockPos first = new BlockPos(2, 2, 2);
        var horizontal = BuiltInRegistries.BLOCK.get(vault("teal_item_vault")).defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X);
        var vertical = BuiltInRegistries.BLOCK.get(vault("rose_vertical_shipping_container"));
        test.setBlock(first, horizontal);
        test.setBlock(first.east(), horizontal);
        test.setBlock(first.east(2), BuiltInRegistries.BLOCK.get(vault("rose_item_vault")).defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X));
        BlockPos bottom = first.south(4);
        test.setBlock(bottom, vertical);
        test.setBlock(bottom.above(), vertical);
        test.runAfterDelay(12, () -> {
            checkStorage(test, first, first.east());
            checkStorage(test, bottom, bottom.above());
            var neighbor = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                test.absolutePos(first.east(2)), Direction.NORTH);
            var joined = test.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                test.absolutePos(first), Direction.NORTH);
            test.assertTrue(neighbor != null && joined.getSlots() == 2 * neighbor.getSlots(),
                "Different colors should stay separate");
            test.succeed();
        });
    }

    private static void checkStorage(GameTestHelper test, BlockPos a, BlockPos b) {
        var level = test.getLevel();
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK, test.absolutePos(a), Direction.NORTH);
        var output = level.getCapability(Capabilities.ItemHandler.BLOCK, test.absolutePos(b), Direction.SOUTH);
        test.assertTrue(input != null && output != null, "Missing vault storage at " + a);
        test.assertTrue(input.insertItem(0, new ItemStack(Items.DIAMOND), false).isEmpty(), "Insertion failed");
        test.assertTrue(output.extractItem(0, 1, false).is(Items.DIAMOND), "Vault failed to join at " + b);
    }
}
