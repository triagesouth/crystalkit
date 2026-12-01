# crystalkit

Client side Fabric mod with a bunch of small tweaks for crystal PvP, all in one jar.

| feature | what it does |
| --- | --- |
| `crystalOptimizer` | hit crystals disappear right away instead of after a round trip to the server, so you can place the next one faster |
| `popCounter` | chat message when someone pops a totem, with the count, and how many they popped when they die |
| `totemHud` | how many totems you have left, next to the hotbar (red at 2 or less) |
| `lowFire` | fire overlay moved down so you can see while burning |
| `smallTotem` | smaller totem pop animation |
| `explosionLimiter` | caps explosion and smoke particles per tick, crystal spam stops eating your fps |
| `hideOwnEffects` | hides your own potion swirls in first person |

Everything is on by default. `/crystalkit` lists the features, `/crystalkit <name>` turns one on or off. Sizes and particle limits are in `config/crystalkit.json`.

Nothing in here plays for you: no auto totem, no auto crystal, no reach. It only changes what you see and removes the wait on hit crystals. Some servers still don't allow crystal optimizers, so check the rules and turn `crystalOptimizer` off if needed.

## Install

Minecraft 26.3, Fabric Loader 0.20.1+, Fabric API. Client only, works on any server.

## Building

`./gradlew build`, jar is in `build/libs`.

## License

MIT
