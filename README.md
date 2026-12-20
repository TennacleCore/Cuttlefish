# Cuttlefish

A Fabric client mod that plays like 1.8.9 on servers that ask for it. Everywhere else, and in singleplayer, the game is
vanilla.

Each server turns on the rules it wants. `/cuttlefish` lists what the one you are on has on.

## Versions

1.21.11, 26.2, 26.3 and 26.4.1, one jar each. Needs Fabric API.

## Building

| | |
|---|---|
| `./gradlew build` | builds and tests every version |
| `./gradlew collect` | puts every jar in `build/libs` |
| `./gradlew :26.4.1:runClient` | starts one version |
| `./gradlew runClientGameTest` | checks each rule in a real client, which opens a window per version |

All versions share `src/`. Where they differ, [Stonecutter](https://stonecutter.kikugie.dev) comments pick the lines.

## Servers

The protocol is three plugin channels, documented with [Polyp](https://github.com/TennacleCore/Polyp), which speaks it.
