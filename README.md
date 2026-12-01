# crystalkit

Client side Fabric mod with a bunch of small tweaks for crystal and anchor PvP, all in one jar. Works on Minecraft 1.21 up to 26.3.

![low fire, pop counter and item counters in game](docs/screenshot.png)

| feature | what it does |
| --- | --- |
| `crystalOptimizer` | hit crystals disappear right away instead of after a round trip to the server |
| `anchorOptimizer` | same for respawn anchors, a charged anchor you blow up is gone right away |
| `popCounter` | message when someone pops a totem, with the count, and how many they popped when they die |
| `countOwnPops` | count your own pops too |
| `popsInActionBar` | show pop messages above the hotbar instead of in chat |
| `itemCounters` | totems, crystals, anchors, glowstone, obsidian, gapples and pearls you have left, next to the hotbar |
| `lowFire` | fire overlay moved down so you can see while burning |
| `hideFire` | no fire overlay at all |
| `smallTotem` | smaller totem pop animation |
| `hideTotemAnimation` | no totem pop animation at all |
| `explosionLimiter` | caps explosion, smoke and totem particles per tick, crystal spam stops eating your fps |
| `hideOwnEffects` | hides your own potion swirls in first person |

Off by default: `popsInActionBar`, `hideFire`, `hideTotemAnimation`. Everything else is on.

`/crystalkit` lists the features, `/crystalkit <name>` turns one on or off. Fire height, totem size, which items get a counter and the particle limits are in `config/crystalkit.json`.

Nothing in here plays for you: no auto totem, no auto crystal, no reach. It only changes what you see and removes the wait on things you break. Some servers don't allow crystal or anchor optimizers, so check the rules and turn them off if needed.

## Install

Download the jar for your Minecraft version from the releases. Needs Fabric Loader 0.16 or newer and Fabric API. Client only, works on any server.

| Minecraft | Java |
| --- | --- |
| 1.21 to 1.21.11 | 21 |
| 26.1 to 26.3 | 25 |

## Building

Every Minecraft version is its own Gradle project in `versions/`. Most code is shared (`src/shared`, `common`), only a few small classes differ between versions (`src/p1_21`, `src/p26_2` and so on).

```
./gradlew build                                   # all versions, jars end up in versions/<mc>/build/libs
./gradlew :common:test                            # unit tests
./gradlew :26.3:runClientGameTest -Pgametest      # starts the game and tests crystal, anchor and pop counter for real
```

## License

MIT
