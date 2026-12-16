package dev.jensh.vibrantvaultsdyedepot.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.ninni.dye_depot.registry.DDDyes;
import java.util.Arrays;
import net.minecraft.world.level.material.MapColor;
import net.zlt.create_vibrant_vaults.block.ModBlocks.VibrantVaultColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = VibrantVaultColor.class, remap = false)
abstract class VaultColorMixin {
    @Invoker("<init>")
    public static VibrantVaultColor vaultDyes$newColor(String name, int ordinal, MapColor mapColor) {
        throw new AssertionError();
    }

    // Vibrant Vaults indexes its blocks and partial models by ordinal. Some lists
    // omit BASE, so the undyed sentinel must still be last, after all real dyes.
    @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 16), allow = 1)
    private static int vaultDyes$moveBase(int ordinal) {
        return ordinal + DDDyes.values().length;
    }

    // Populate the array before the upstream enum builds its name and ID codecs.
    @ModifyReturnValue(method = "$values", at = @At("RETURN"))
    private static VibrantVaultColor[] vaultDyes$insertColors(VibrantVaultColor[] original) {
        DDDyes[] dyes = DDDyes.values();
        int index = original.length - 1;
        VibrantVaultColor[] colors = Arrays.copyOf(original, original.length + dyes.length);
        colors[colors.length - 1] = original[index];
        for (DDDyes dye : dyes) {
            colors[index] = vaultDyes$newColor(dye.name(), index, dye.getMapColor());
            index++;
        }
        return colors;
    }
}
