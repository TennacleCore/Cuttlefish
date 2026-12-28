# Cuttlefish

A Fabric client mod that plays like 1.8.9 on servers that ask for it. Everywhere else, and in singleplayer, the game
plays like vanilla.

Each server turns on the rules it wants. `/cuttlefish` lists what the one you are on has on.

`/cuttlefish settings` (or `/cf settings`) opens your own settings, and so does Mod Menu if you have it. Each is a command too:

| | |
|---|---|
| `/cf set server_rules true` or `false` | whether servers may turn on their rules. On by default. With it off you play like vanilla, and a server can keep you out of games that need its rules. Turned off during a game, it waits until that game is over |
| `/cf set smooth_particles true` or `false` | particles change their picture every frame instead of 20 times a second. On by default |
| `/cf set sneak_camera server`, `modern`, `1.8` or `1.7` | how the view moves when you sneak: as the server's rules have it (the default), the modern glide, 1.8's snap or 1.7's glide. Your aim is not affected |

To see a server's rules on the F3 screen, press F3 + F6 and turn on `cuttlefish:rules`.

## Kept modern on purpose

Some of what 1.8.9 did was a bug, so Cuttlefish never copies it:

- **Mouse delay.** 1.8.9 aims clicks and the block outline with the head turn from the previous tick, so a fast sweep
  places against a block the crosshair has already left. Patcher's Mouse Delay Fix removes it.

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
| `python tests.py` | only the suites the uncommitted changes can affect, one client at a time. `--since <ref>` compares against a commit, `--versions 26.4.1` picks versions, `--all` runs everything |
| `./gradlew :26.4.1:runClientChecks -Pchecks=Block,Screen` | only those parts of the checks |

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

The protocol is a few plugin channels, documented with [Polyp](https://github.com/TennacleCore/Polyp), which speaks it.

## Other mods

`io.github.term4.cuttlefish.api.CuttlefishApi` reads what Cuttlefish is doing, on the client thread, and changes nothing:

- `state()`: the game the server says the player is in (with its family, such as Bed Wars over Solo), the profile in use
  and where it came from, every look's value, and every server rule that is on with its numbers.
- `look(id)`, `ruleOn(id)`: one value. A look set to `server` is decided by a rule.
- `why(id)`: where a look's or rule's value comes from, as `/cf why` says it.
- `CHANGED`: a Fabric event, fired after a tick in which any of that changed, with the state before and after. A profile
  that the game switched in names the game in `switchedFor`.
