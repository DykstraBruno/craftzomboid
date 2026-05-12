# Build & Dev Setup

## One-time prereqs

1. **JDK 17** — Adoptium Temurin recommended. Set `JAVA_HOME`.
2. **Gradle wrapper** — not yet committed. From any existing Gradle 8 install run:

   ```bash
   gradle wrapper --gradle-version 8.4
   ```

   This writes `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`,
   `gradle/wrapper/gradle-wrapper.properties`. Commit those four files.

   (Until then, `./gradlew` won't exist. Use a system Gradle 8 for the bootstrap.)

3. First Gradle run downloads Forge MDK, decompiles Minecraft, and applies
   Parchment mappings — expect ~5–10 minutes on first invoke.

## Common tasks

```powershell
./gradlew.bat build              # compile + jar
./gradlew.bat runClient          # launch dev client
./gradlew.bat runServer          # dedicated dev server
./gradlew.bat runGameTestServer  # gametest harness
./gradlew.bat runData            # regenerate datagen outputs
./gradlew.bat genIntellijRuns    # IDE run configs
```

## Project structure check

After scaffold, `src/main/java/com/craftzomboid/` should contain:

- `CraftZomboid.java` — `@Mod` entry
- `registry/` — eight `DeferredRegister` initializers

`src/main/resources/` should contain:

- `META-INF/mods.toml`
- `pack.mcmeta`
- `assets/craftzomboid/lang/en_us.json`

If any file is missing, re-pull or open an issue.

## Troubleshooting

- **`Could not find net.minecraftforge:forge:1.20.1-47.3.0`** — bump `forge_version`
  in `gradle.properties` to a published 1.20.1 build. Check
  https://files.minecraftforge.net/.
- **Parchment mapping fails** — set `mapping_version` to a date listed at
  https://parchmentmc.org/docs/getting-started.
- **`runClient` crashes on missing assets** — ensure `pack.mcmeta` and
  `mods.toml` are inside `src/main/resources/` (not the project root).
