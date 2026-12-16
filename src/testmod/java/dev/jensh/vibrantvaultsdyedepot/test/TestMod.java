package dev.jensh.vibrantvaultsdyedepot.test;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("vibrant_vaults_dye_depot_test")
public final class TestMod {
    public TestMod() {
        if (FMLEnvironment.dist.isClient() && System.getProperty("vibrantvaultsdyedepot.smoke") != null) {
            Smoke.register();
        }
    }
}
