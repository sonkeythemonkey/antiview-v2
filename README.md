# AntiView

Fabric client mod for Minecraft Java **26.2** and **1.21.11**. When your scoreboard shows
`Spectators 1` (or more), it sends `/roll`, waits for the world to switch, then sends `/is`.

## Build with GitHub
1. Create a new repository and upload everything in this folder (the *contents*, so `common/` is at the top level).
2. Check that `.github/workflows/build.yml` is there. It is a hidden folder and drag-and-drop can skip it.
   If it is missing: **Add file > Create new file**, name it `.github/workflows/build.yml`, paste the contents.
3. Open **Actions > Build AntiView** (use **Run workflow** if it has not started).
4. Download `antiview-26.2` or `antiview-1.21.11` from the finished run's **Artifacts** and unzip to get the jar.

Building locally instead: Gradle 9.9.4, then `gradle -p mc-26.2 build` (JDK 25) or
`gradle -p mc-1.21.11 build` (JDK 25). Jars appear in `mc-*/build/libs/`.

## Install
Install Fabric Loader (0.19.0 or newer) for your version and put the matching jar in `.minecraft/mods`.
Fabric API is **not** needed.

## In-game commands
`/antiview on`, `/antiview off`, or `/antiview` to see the current state. The choice is saved.

## Behaviour
- Fires on the same tick the count appears.
- No cooldown. The same viewer does not retrigger it; a higher count (someone new) does.
  A viewer who leaves (count lower for 0.5 s) and comes back triggers it again.
- `/is` is sent only after the world has switched and stayed loaded for 1 s.
- No switch within 20 s: `/is` is not sent. `/is` not switching within 10 s: retried once.

## Config: `config/antiview.json`
Created on first launch; restart after editing. `server`, `rollCommand`, `returnCommand`, `enabled`,
timing values in ticks (20 = 1 s), and `debug` (logs the sidebar lines to `latest.log`).
To test in singleplayer set `server` to `""`.

## Limitations
- Detection relies only on the sidebar. Spectators the server does not list there cannot be detected,
  and the mod cannot tell who is watching.
- A viewer can see you until the server moves you.
- A `/roll` that moves you inside the same world (no respawn) is treated as failed.
- Server rules may forbid automated commands. Ask MergeMC staff before using it.
