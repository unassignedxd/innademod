# Inna de Mod

A small server-side Fabric mod for Minecraft 26.3.

## Features

- Plays the custom respawn sound after a player respawns.
- Adds a craftable chunk loader. Craft it with one netherite block in the
  center and eight obsidian around it. Each placed loader keeps the chunk it is
  in and the surrounding eight chunks loaded.
- Shares cured-villager discounts with connected players. A villager's normal
  reputation gossip determines the discount while at least one player with
  that cure gossip is online, so vanilla gossip decay still applies.

## Configuration

On the first server start, the mod creates `config/innademod.properties` in the
server's working directory. Set either option to `false` to disable that
feature, then restart the server:

```properties
chunkLoaderEnabled=true
sharedCureDiscountEnabled=true
```

Turning the chunk loader off releases the forced chunks the next time each
loader block entity ticks. Removing a loader also releases its 3×3 area.

## Build

Use JDK 25 and run `./gradlew build` (or `gradlew.bat build` on Windows).
