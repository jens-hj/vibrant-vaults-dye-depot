# Vibrant Vaults × Dye Depot

A NeoForge 1.21.1 add-on for Create 6.0.10, Create Vibrant Vaults 0.3.2 and Dye Depot 2.1.3. Install on the client and server. See [the player guide](docs/MODRINTH.md) for crafting and installation.

## Development

The Nix shell provides Gradle's JVM, the Java 21 game toolchain, Python, Pillow and Xvfb. Dependencies are resolved from Modrinth Maven using version IDs in `gradle.properties`.

```sh
nix develop -c ./gradlew build compileTestmodJava
nix develop -c ./gradlew runGameTestServer
nix develop -c python3 scripts/headless.py ./gradlew runSmoke
nix develop -c ./gradlew modrinth -PmodrinthDryRun
```

The game tests check all 160 variants for dyeing, washing ingredients, block entities and applicable vault conversions. They also transfer items through two joined vaults in both orientations. The headless client checks item and block models, translations, 1,136 atlas entries and 16 distinct vault palettes. Test code is isolated in `src/testmod`.

## Compatibility

The mixin inserts Dye Depot's colors before the final BASE entry in Vibrant Vaults’ color enum. This lets its registries, creative tab, renderers and connectivity code handle the new blocks. Since the injection relies on the enum layout, the add-on requires exactly Vibrant Vaults 0.3.2. Check both the enum and generated resources before changing that constraint.

`scripts/generate.py` expands the MIT-licensed Vibrant Vaults JSON templates into new blockstates, models, recipes, advancements, loot tables, language entries and additive tags during the build. The atlas source compares each installed white and black texture and tints the pixels that differ. A resource pack can supply a replacement at a new color's texture path. The in-game icon is drawn by `scripts/gen_icon.py`.

## Credits and license

[Create Vibrant Vaults](https://github.com/ZLT9/create-vibrant-vaults) by ZLT provides the templates and original art. Its [MIT notice](LICENSE-VIBRANT-VAULTS) ships in the jar. The add-on is [MIT licensed](LICENSE). OpenAI Codex wrote the integration, tests, resource generator, icon script and documentation.
