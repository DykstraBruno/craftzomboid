# CraftZomboid — Technical Plan

Minecraft mod recreating Project Zomboid mechanics.

## Stack

- **Platform:** Forge 1.20.1
- **Java:** 17
- **Mappings:** Parchment (latest 1.20.1)
- **Mod ID:** `craftzomboid`
- **Base package:** `com.craftzomboid`
- **Gradle:** ForgeGradle 6.x, MDK template

## Top-level architecture

Side-aware design. Authoritative state lives on the server; client receives sync packets and renders HUD.

```
src/main/java/com/craftzomboid/
  CraftZomboid.java                 # @Mod entry, common setup, event bus wiring
  registry/
    ModItems.java                   # DeferredRegister<Item>
    ModBlocks.java
    ModEntities.java
    ModEffects.java                 # MobEffect (Bored, Panicked, Hypothermia, etc.)
    ModSounds.java
    ModCapabilities.java
    ModAttachments.java             # PlayerStats, BodyPartHealth attachers
    ModMenus.java                   # MenuType (ProximityLoot, etc.)
    ModRecipeTypes.java
    ModParticles.java
    ModDamageTypes.java             # ResourceKey<DamageType> for bite/scratch
    ModTags.java                    # ItemTags / BlockTags / EntityTags
    ModStructures.java              # CitySettlement, StoryHouse
  needs/
    PlayerStats.java                # Capability data: hunger, thirst, fatigue,
                                    #   panic, temperature, boredom, happiness,
                                    #   weight, calories
    PlayerStatsProvider.java        # ICapabilitySerializable
    PlayerStatsAttacher.java        # AttachCapabilitiesEvent
    PlayerStatsTicker.java          # PlayerTickEvent: decrement / clamp / apply
    BodyPartHealth.java             # 6 BodyPart enums + Wound list per part
    BodyPart.java                   # enum: HEAD, TORSO, L_ARM, R_ARM, L_LEG, R_LEG
    Wound.java                      # record(WoundType, severity, bleedRate,
                                    #   infected, bandaged, treatedClean)
    WoundType.java                  # SCRATCH, BITE, LACERATION, BURN, FRACTURE
    Moodle.java                     # PZ-style icon: Hungry, Thirsty, Tired,
                                    #   Panicked, Bored, Sad, Sick, Bleeding,
                                    #   Pain, Hyperthermic, Hypothermic
    CalorieSystem.java              # food calories -> weight delta
    TemperatureModel.java           # ambient + biome + clothing + wetness
  survival/
    SpoilageHandler.java            # tick perishable stacks, advance NBT epoch,
                                    #   transition fresh -> stale -> rotten
    Perishable.java                 # item tag + NBT key constants
    refrigeration/
      FridgeBlock.java              # slows spoilage when powered/lit
      FridgeBlockEntity.java
    ProximityLootHandler.java       # BFS containers in radius, build virtual
                                    #   ItemHandler, open ProximityLootMenu
    ProximityLootMenu.java
    tools/
      CrowbarItem.java              # forces doors/windows; bonus to zombies
      CanOpenerItem.java
      ItemAbilityHooks.java         # knife/spoon opens canned food via right-
                                    #   click on can item (ItemAbilityEvent)
  combat/
    WeaponProfile.java              # damage type: BLUNT / BLADED / PIERCE,
                                    #   knockback, swing speed, dura cost,
                                    #   crit-vs-zombie, dismember chance
    WeaponRegistry.java             # map Item -> WeaponProfile via tags
    DurabilityHudOverlay.java       # large visible bar over hotbar slot
    InfectionHandler.java           # roll on bite/scratch, schedule fever
    InfectionState.java             # stage 0..3, time-to-death ticks
  zombie/
    CraftZombieEntity.java          # extends Monster, not vanilla Zombie
    SoundPerceptionManager.java     # WorldSavedData listing recent loud events
                                    #   (volume, pos, expiry)
    goals/
      InvestigateSoundGoal.java
      WanderHordeGoal.java
      ShamblerMeleeGoal.java
      BreakBarricadeGoal.java
    SoundEmissionMixin / Event      # vanilla SoundEvents push into manager
                                    #   (Forge: PlayLevelSoundEvent)
  worldgen/
    structures/
      CitySettlementStructure.java  # Jigsaw, large radius, processor lists
      StoryHouseStructure.java      # smaller, hand-curated, rare
      ZombiePopulator.java          # post-place: spawn zombies on roads,
                                    #   place corpses, barricade blocks
    biome/
      ModBiomeModifier.java         # disable vanilla mob spawning in city
                                    #   biomes; inject CraftZombie
    SeasonData.java                 # WorldSavedData: day-of-year, season
    WeatherTempModifier.java        # reads vanilla weather + season -> ambient
  network/
    NetworkHandler.java             # SimpleChannel setup
    SyncStatsPacket.java            # S2C
    SyncBodyHealthPacket.java       # S2C
    OpenProximityLootPacket.java    # C2S
    TreatBodyPartPacket.java        # C2S (player UI -> server applies bandage)
    SoundEmitPacket.java            # only if needed; mostly server-side
  client/
    hud/
      NeedsHudOverlay.java          # bars + moodle icons
      BodyDiagramScreen.java        # PZ-style body silhouette w/ wound list
      DurabilityHudOverlay.java
    screen/
      ProximityLootScreen.java
      HealthScreen.java
    ClientEvents.java               # keybind to open BodyDiagramScreen
    ClientNetworkHandler.java
  events/
    LivingDamageHandler.java        # route to BodyPartHealth; roll infection
    PlayerAttackHandler.java        # apply WeaponProfile on hit
    ServerTickHandler.java          # global tick counters (spoilage cadence)
  util/
    DamageRouting.java              # decide which BodyPart took the hit
    RandomUtil.java
src/main/resources/
  META-INF/mods.toml
  pack.mcmeta
  assets/craftzomboid/
    blockstates/  models/  textures/  sounds.json  lang/en_us.json
    sounds/       gui/
  data/craftzomboid/
    tags/         loot_tables/    recipes/    worldgen/
    damage_type/
```

## Capabilities vs Forge 1.20.1

Forge 1.20.1 still uses **Capabilities API** (not the AttachmentTypes from NeoForge). Two main caps attached to `Player`:

- `PLAYER_STATS_CAP` → `PlayerStats` (continuous-value needs)
- `BODY_HEALTH_CAP` → `BodyPartHealth` (discrete wounds per part)

Both implement `ICapabilitySerializable<CompoundTag>` and persist across death (clone on `PlayerEvent.Clone`, copy if `event.isWasDeath()` but only the chronic infection flag — fresh respawn resets stats).

For item spoilage state, store directly in `ItemStack.getTag()` with keys `cz:spawn_tick`, `cz:state` (`FRESH`/`STALE`/`ROTTEN`). No capability needed.

## Phase 0 — Scaffold (no gameplay yet)

- `build.gradle` + `gradle.properties` from MDK
- `mods.toml`, `pack.mcmeta`
- `CraftZomboid.java` main + creative tab
- Datagen entrypoint (`GatherDataEvent`) for lang, item models, tags
- Empty registries for Items/Blocks/Entities/Effects/Sounds/MenuTypes/DamageTypes
- CI: GitHub Action `./gradlew build`
- README.md (build/run instructions)

**Exit criteria:** `runClient` boots into menu, mod listed.

## Phase 1 — Needs & status (largest phase)

### 1.1 PlayerStats capability

Fields (all `float`, range and decay rate TBD per playtest):

| Field         | Range  | Decay direction              | Affects                              |
|---------------|--------|------------------------------|--------------------------------------|
| `hunger`      | 0..100 | drops over time              | low → starve damage, panic +         |
| `thirst`      | 0..100 | drops faster than hunger     | low → confusion + damage             |
| `fatigue`     | 0..100 | rises with activity/awake    | high → slow swing, panic +           |
| `panic`       | 0..100 | rises near zombies/dark      | high → shake, aim penalty            |
| `boredom`     | 0..100 | rises when idle              | high → unhappy, sad moodle           |
| `happiness`   | 0..100 | rises from comfort food/read | low → sad moodle, panic +            |
| `temperature` | -10..40°C | env + clothing + wet      | low → hypo, high → hyper             |
| `weight`      | 40..150 kg | calorie integral         | extremes → speed/fatigue penalties   |
| `calories`    | rolling daily counter | reset 24000 ticks | weight delta                  |

Decay runs every N ticks (e.g. every 20t = 1s) inside `PlayerStatsTicker`. Server-only mutation; sync via `SyncStatsPacket` on change throttled to every 5 ticks or on threshold cross.

### 1.2 BodyPartHealth capability

Six `BodyPart`s, each holds `List<Wound>`. `Wound` record:

```java
record Wound(
    WoundType type,
    float severity,     // 0..1
    float bleedRate,    // per-tick HP loss when unbandaged
    boolean infected,   // generic local infection (not zombie)
    boolean zombified,  // zombie virus — terminal
    boolean bandaged,
    boolean cleaned,    // disinfected
    long appliedTick
) {}
```

Tick logic per wound:
- bleed → `player.hurt(...)` from `cz:bleeding` damage type
- if `!cleaned` random chance → `infected = true`
- `bandaged` reduces bleed by 80%, cleaned bandage reduces infection chance to ~0
- wounds heal slowly (severity decays) only when bandaged + not bleeding

### 1.3 Wound treatment items

- `bandage` — stops bleeding, no infection prevention
- `sterilized_bandage` — bandage + cleaned flag
- `disinfectant` — sets `cleaned = true` on existing wound, single use w/ remaining doses NBT
- `suture_needle_thread` — instantly reduce severity by X for laceration
- `splint` — required for `FRACTURE`; restores mobility
- `painkillers` — temporary moodle `Pain` suppression (potion effect)

Interaction model: open `BodyDiagramScreen` (keybind `H`), click a wound → context menu of applicable items in inventory → C2S `TreatBodyPartPacket(bodyPart, woundIndex, itemSlot)`.

### 1.4 Moodles (HUD)

Icons in top-right, fade in/out. Each moodle = function of stat thresholds, e.g.:

```
Hungry      = hunger < 60   (levels at 60/40/20/5)
Thirsty     = thirst < 70
Tired       = fatigue > 60
Panicked    = panic > 30
Bored       = boredom > 50
Sad         = happiness < 40
Bleeding    = any wound bleedRate > 0
Pain        = sum(severity) > 0.4
Sick        = any wound.infected
Zombified   = any wound.zombified  (hidden first day)
Hypothermic = temperature < 5
Hyperthermic= temperature > 35
```

Render via `RenderGuiOverlayEvent.Pre` registered to a custom overlay slot.

### 1.5 Damage routing

Hook `LivingHurtEvent` on `Player`:
1. Pick `BodyPart` via attacker geometry + RNG weight (head 10%, torso 40%, arms 25%, legs 25%).
2. Map vanilla DamageSource → candidate `WoundType` (zombie melee → SCRATCH/BITE/LACERATION, fire → BURN, fall → FRACTURE).
3. Push `Wound` onto that body part.
4. Forward residual damage to vanilla health.

### 1.6 Network

`SimpleChannel` on `craftzomboid:main`, version `"1"`. Packets:

- `S2CSyncStats(uuid, statsNbt)`
- `S2CSyncBodyHealth(uuid, bodyNbt)` (self + others if visible — for now self only)
- `C2STreatBodyPart(part, woundIdx, slot)`
- `C2SOpenBodyDiagram()` (no-op, but reserved for server validation)

**Exit criteria:** stats decay, moodles render, wound on bite + bandage UX, fridge slows spoilage (Phase 2 will add fridge — for Phase 1 just plumb the data).

## Phase 2 — Survival mechanics

### 2.1 Food spoilage

- `craftzomboid:perishable` item tag
- Items in this tag get NBT on first observation: `cz:created = level.getGameTime()`
- `SpoilageHandler` ticks **inventories**, not loose stacks — runs in `PlayerTickEvent`, `BlockEntityTickEvent` for our containers, and `ItemEntityTickEvent` (throttled).
- Stage transitions at config-defined tick counts:
  - FRESH (default), STALE (50%), ROTTEN (100%)
  - ROTTEN items: re-tag display name red, eating applies `Food Sickness` effect
- Fridge: when block entity ticks the items inside, advance their internal `cz:created` by 75% of elapsed (i.e. spoil at 25% rate).

### 2.2 Proximity inventory

- Keybind `R` (or `G`) while sneaking → C2S `OpenProximityLootPacket(playerPos)`
- Server: BFS within 4-block radius collecting:
  - Any `BlockEntity` exposing `IItemHandler` capability
  - Any nearby `LivingEntity` that's dead (`isDeadOrDying`) and our `Corpse` entity
- Wrap collected handlers into `CombinedInvWrapper`, open `ProximityLootMenu` with read/write delegation
- UI: scrollable list pane (left) + player inventory (right). Each source is a header row.

### 2.3 Tools

- `crowbar`: right-click vanilla `DoorBlock`/`TrapDoorBlock`/window pane while sneaking → opens or breaks lock (custom blockstate `cz:locked` if door came from city gen). Also +50% blunt damage vs zombies, low dura cost.
- `can_opener`: opens `cz:canned_*` items into food contents.
- `ItemAbilityHooks`: knife and spoon items can also open cans, slower + chance to damage knife / lose food.

## Phase 3 — Zombies & combat

### 3.1 CraftZombieEntity

- New entity, **not** subclass of vanilla `Zombie` (avoids vanilla AI). Extends `Monster`.
- Variants: `Shambler` (slow, default), `Crawler` (legs gone, fast forward only when close), `Stalker` (alerts horde on hit). Variant = data field.
- Attributes: low speed, moderate damage, low HP (one good blunt headshot kills).
- Drops: rotten flesh + clothing scraps + RNG for keys.

### 3.2 Sound perception

`SoundPerceptionManager extends SavedData` keeps a ring of recent events:

```java
record SoundEvent(BlockPos pos, float volume, long expiryTick, SoundCategory cat) {}
```

Push entries from:
- `PlayLevelSoundEvent.Pre` (Forge event) — any vanilla sound above a volume threshold
- Player gun fire, door break, generator start, alarm clock, car alarm (we register our own and feed them in)

`InvestigateSoundGoal`: each tick zombies pull nearest unexpired event within hearing radius (volume × falloff), pathfind to it, expire goal after N seconds at the position.

### 3.3 Combat

`WeaponProfile` resolved from item tags:

| Tag                          | Class   | Notes                                    |
|------------------------------|---------|------------------------------------------|
| `craftzomboid:blunt_weapon`  | BLUNT   | bat, crowbar, hammer — high knockback    |
| `craftzomboid:bladed_weapon` | BLADED  | knife, axe, machete — bleed proc         |
| `craftzomboid:piercing`      | PIERCE  | spear, screwdriver — durability cheap    |

Override `Item.hurtEnemy` via subclass or event (`AttackEntityEvent` then re-apply). Headshot detection via attacker pitch + hit-Y vs target height → multiplier.

Durability HUD: large bar above hotbar slot of selected weapon (only weapons in our tags). Cracking SFX at <20%.

### 3.4 Infection

On zombie hit producing BITE: 100% wound infection chance = `zombified=true`. SCRATCH: 7%. LACERATION (from zombie nails): 25%. (Configurable.)

`InfectionHandler` schedules stages:
- 0–6 in-game hours: asymptomatic
- 6–24h: queasy moodle, panic +
- 24–48h: fever, slow, hp drain
- 48h: death → spawn zombie at corpse position with player's clothing (no inventory transfer — items stay on corpse for `ProximityLootMenu`)

No cure. Player can suicide / be ended early.

## Phase 4 — World & exploration

### 4.1 City generation

- Jigsaw `Structure` (`CitySettlementStructure`) with large piece pool: house, store, gas station, road, parking lot, intersection.
- Heightmap-locked, only on plains/savanna analogue biome. Spacing ~80 chunks.
- Processor list: replace 30% of windows with broken-window block (custom), 10% of doors with `locked=true` variant.
- Post-place `ZombiePopulator`: spawn 1–4 `Shambler`s per house, scatter `corpse` entities.

### 4.2 Story houses

Smaller standalone structures, hand-built via NBT. Themes:
- Barricaded house with dead survivor + journal item + ample canned food
- Crashed van with weapons + heavy zombie cluster
- Pharmacy with antibiotics (delays infection but doesn't cure)

### 4.3 Seasons & climate

- `SeasonData extends SavedData`: tracks `dayOfYear (0..120)` and `season` enum.
- 4 seasons × 30 days = 120-day cycle.
- `WeatherTempModifier` reads `season + biome.baseTemperature + weather + timeOfDay + altitude` → ambient temperature fed to `PlayerStats.temperature`.
- Crops: vanilla growth multipliers per season (winter ≈ 0, spring/summer normal, autumn 0.5).
- Loot weights in city pieces shift slightly by season (winter → more canned food gone from stores, more bodies).

## Cross-cutting concerns

### Config

`craftzomboid-common.toml` (server-authoritative) and `craftzomboid-client.toml`:
- Stat decay rates
- Infection chances per wound type
- Sound perception radius/falloff
- Zombie spawn density multipliers
- Spoilage tick rate / fridge multiplier
- Toggle each major system (so testers can isolate)

### Compat & boundaries

- No replacement of vanilla `Zombie` (mod-pack friendly; ours is parallel).
- Vanilla hunger bar **hidden** when our system active; we still set vanilla `FoodData.foodLevel` to a safe value to avoid sprint break.
- JEI optional dep — add categories for can-opening and spoilage chain.
- Curios optional — better clothing slots later.

### Data flow rule

Server is single source of truth. Client never decides health/stat changes. Client UI sends C2S intent packets; server validates (slot has bandage? player not dead? body part exists?) and broadcasts new state.

### Testing

- GameTest framework for spoilage transitions and fridge multiplier
- Unit tests (JUnit) for `WeaponProfile` resolution and `TemperatureModel` formulas (pure functions)
- Manual checklist per phase in `TESTING.md`

## Build order (concrete ticket list)

1. Phase 0 scaffold + Items/Blocks/Entities deferred registers wired
2. `PlayerStats` capability + provider + ticker, no UI
3. `SyncStatsPacket` + minimal HUD (bars only)
4. Moodle icons
5. `BodyPartHealth` capability + provider + damage routing
6. `BodyDiagramScreen` + treatment packets + bandage / disinfectant items
7. Temperature model + clothing slots stub
8. `Perishable` tag + `SpoilageHandler`
9. `FridgeBlock` + entity
10. `ProximityLootMenu` + keybind
11. `CrowbarItem`, `CanOpenerItem`, knife-can ability
12. `CraftZombieEntity` + variants + spawn rules
13. `SoundPerceptionManager` + `InvestigateSoundGoal`
14. `WeaponProfile` + durability overlay + headshot logic
15. `InfectionHandler` + stages
16. `CitySettlementStructure` + house pieces
17. `StoryHouseStructure` + curated NBT
18. `SeasonData` + crop multipliers

Each step ends with a runnable client (`./gradlew runClient`) and a manual smoke test.

## Open questions for next round

1. Hardcore-only or also a "casual" config preset?
2. Multiplayer scope — full coop with per-player infection sync (default yes), or single-player focus first?
3. Custom skybox / lighting tint when panic high (PZ has color desaturation on stress)? Adds client renderer work.
4. Vehicles in scope at all? PZ leans on them heavily; massive scope add.
5. Skill/XP system (carpentry, aiming, fitness) — Phase 5 or out of scope?
