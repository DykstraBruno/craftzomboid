# CraftZomboid

A Minecraft mod that rebuilds the survival systems of **Project Zomboid** inside Minecraft.

> Hardcore zombie-apocalypse survival. Multi-layered status bars, body-part wounds, food spoilage, sound-driven zombie AI, generated abandoned cities, seasons, and permanent infection.

**Status:** early development — Phase 0 scaffold.

---

## Stack

| Component   | Version            |
|-------------|--------------------|
| Minecraft   | 1.20.1             |
| Mod loader  | Forge 47.x         |
| Language    | Java 17            |
| Mappings    | Parchment (1.20.1) |
| Build tool  | Gradle 8 / ForgeGradle 6 |

## Feature roadmap

Tracked in detail in [PROJECT_PLAN.md](PROJECT_PLAN.md). High-level:

### 1. Needs & status
- Bars: health, hunger, thirst, fatigue, panic, temperature
- Calorie/weight system, boredom and happiness
- Detailed body-part health (head, torso, arms, legs) with wounds: scratch, bite, laceration, burn, fracture, bleeding, infected
- First-aid items: bandage, sterilized bandage, disinfectant, suture needle, splint, painkillers
- Project-Zomboid-style moodle icons

### 2. Realistic survival
- Food spoilage over time, slowed by refrigeration
- Proximity loot UI: see and pull from every nearby container (and corpses) in one window
- Tools: crowbar (force doors/windows), can opener, can-open via knife or spoon

### 3. Reworked zombies & combat
- Custom zombie entity (parallel to vanilla, does not replace it)
- Sound perception: car alarms, gunfire, doors break, alarm clocks attract hordes
- Weapon profiles: blunt vs bladed vs piercing, visible durability, headshot multiplier
- Permanent infection on bite/scratch — no cure, only delay

### 4. World & exploration
- Generated abandoned cities via Jigsaw structures: houses, stores, gas stations, parking lots
- Story zones: barricaded survivor houses, crashed vans, pharmacies with antibiotics
- Seasons (4 × 30 days) affecting ambient temperature and crop growth

## Project layout

```
src/main/java/com/craftzomboid/
  CraftZomboid.java         entry point (@Mod)
  registry/                 DeferredRegister sets
  needs/                    PlayerStats, BodyPartHealth, moodles
  survival/                 spoilage, fridge, proximity loot, tools
  combat/                   weapon profiles, durability HUD, infection
  zombie/                   CraftZombieEntity, AI goals, sound perception
  worldgen/                 city structures, story houses, seasons
  network/                  SimpleChannel packets
  client/                   HUD overlays, screens
  events/                   Forge event handlers
src/main/resources/
  META-INF/mods.toml
  assets/craftzomboid/      models, textures, lang, sounds
  data/craftzomboid/        tags, loot tables, recipes, worldgen
```

Full file-by-file plan in [PROJECT_PLAN.md](PROJECT_PLAN.md).

## Building

Requires **JDK 17** on `PATH` or `JAVA_HOME`.

```bash
# Windows PowerShell
./gradlew.bat build
```

```bash
# bash / zsh
./gradlew build
```

Artifact lands in `build/libs/craftzomboid-<version>.jar`.

## Running in dev

```bash
./gradlew runClient        # launches Minecraft with mod loaded
./gradlew runServer        # dedicated server
./gradlew runGameTestServer
```

First run downloads dependencies and decompiles Minecraft — expect ~5 minutes.

## IDE setup

```bash
./gradlew genIntellijRuns   # IntelliJ
./gradlew genEclipseRuns    # Eclipse
```

Then import the project as a Gradle project.

## Design rules

- **Server is the source of truth.** Client never mutates stats or wounds; it sends intent packets and renders synced state.
- **No vanilla replacement.** Our zombie is a separate entity. Vanilla zombies still spawn (or can be disabled via config). This keeps the mod modpack-friendly.
- **Capability-based player data.** `PlayerStatsCapability` and `BodyPartHealthCapability` are attached to every player and serialized with the world.
- **Side-aware code.** Anything touching `Minecraft.getInstance()` lives under `client/` and is guarded by `DistExecutor`.

## Configuration

Two config files generated on first run:

- `config/craftzomboid-common.toml` — synced to clients; decay rates, infection chances, spawn densities
- `config/craftzomboid-client.toml` — HUD position, keybinds, optional FX

Each major system has a kill-switch toggle so testers can isolate behavior.

## Contributing

Branching:
- `main` — release-ready
- `phase/<n>-<topic>` — work-in-progress feature branches
- Conventional Commits (`feat:`, `fix:`, `refactor:`, `chore:`)

Open a PR against `main`. CI runs `./gradlew build` and the GameTest suite.

## License

TBD (proposed: All-Rights-Reserved during early dev, transition to MIT or LGPL once API surface stabilizes).

## Disclaimer

CraftZomboid is an unofficial fan project. Not affiliated with **The Indie Stone** (creators of Project Zomboid) or **Mojang**. Project Zomboid and Minecraft are trademarks of their respective owners.
