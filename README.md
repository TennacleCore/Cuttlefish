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
| `./gradlew --parallel runClientGameTest` | checks each rule and walks the recorded courses in a real client, which opens a window per version |

All versions share `src/`. Where they differ, [Stonecutter](https://stonecutter.kikugie.dev) comments pick the lines.

## Recording 1.8.9

`recorder/` runs the real 1.8.9 player and block code, without a window, and writes what it does to
`src/test/resources/legacy`: every block state's boxes, and every tick of each course in `recorder/courses`. The mod is
tested against those files. It needs an MCP-919 checkout with its libraries and a JDK 21 or newer:

```
sh recorder/record.sh ../MCP-919
```

`recorder/table.py` turns the boxes into the table the mod ships.

## Servers

The protocol is three plugin channels, documented with [Polyp](https://github.com/TennacleCore/Polyp), which speaks it.
