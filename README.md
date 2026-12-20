# Cuttlefish

A Fabric client mod that plays like 1.8.9 on servers that ask for it. Everywhere else, and in singleplayer, the game
plays like vanilla.

Each server turns on the rules it wants. `/cuttlefish` lists what the one you are on has on.

Your own settings work everywhere and change only what you see:

| | |
|---|---|
| `/cuttlefish smooth_particles true` or `false` | particles change their picture every frame instead of 20 times a second. On by default |
| `/cuttlefish sneak_camera server`, `modern`, `1.8` or `1.7` | how the view moves when you sneak: as the server's rules have it (the default), the modern glide, 1.8's snap or 1.7's glide. Your aim is not affected |

## Versions

1.21.11, 26.2, 26.3 and 26.4.1, one jar each. Needs Fabric API.

## Building

| | |
|---|---|
| `./gradlew build` | builds and tests every version |
| `./gradlew collect` | puts every jar in `build/libs` |
| `./gradlew :26.4.1:runClient` | starts one version |
| `./gradlew --parallel --max-workers=6 gameTests` | checks each rule and walks the recorded courses in real clients, three per version, which open windows |
| `./gradlew :26.4.1:runClientGameTest` | the same in one window, for one version |

All versions share `src/`. Where they differ, [Stonecutter](https://stonecutter.kikugie.dev) comments pick the lines.

## Recording 1.8.9

`recorder/` runs the real 1.8.9 player and block code, without a window, and writes what it does to
`src/test/resources/legacy`: every block state's boxes, every tick of each course in `recorder/courses`, and every tick of each fishing
hook in `recorder/hooks`, and how fast each tool digs each block. The mod is
tested against those files. It needs an MCP-919 checkout with its libraries and a JDK 21 or newer:

```
sh recorder/record.sh ../MCP-919
```

`recorder/table.py` turns the boxes into the table the mod ships, and `recorder/mining.py` does the same for mining.

## Servers

The protocol is three plugin channels, documented with [Polyp](https://github.com/TennacleCore/Polyp), which speaks it.
