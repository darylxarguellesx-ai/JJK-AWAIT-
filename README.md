# Minecraft JJK AWAIT  (Fabric, Minecraft 1.21.1)

A Jujutsu Kaisen-inspired mod. Names, creatures and art are original.

## Install
1. Install Fabric Loader 0.16+ for Minecraft 1.21.1 and Fabric API 0.115.4+1.21.1.
2. Put `jjk-await-1.0.0.jar` in your `mods` folder.

## Build (JDK 21 required)
    ./gradlew build        # jar appears in build/libs/jjk-await-1.0.0.jar
Or push this folder to GitHub: the included Actions workflow builds the jar for you.

## How to play
- You spawn with the **Origin Tome**. Right-click it and choose a path (permanent):
  - **Boundless Sorcerer** (Gojo-style): *Boundless Veil* (key **V** or right-click the Tome) blocks hits
    and turns projectiles away, draining curse energy. *Sixfold Sight*: curses within 32 blocks glow,
    night vision, and double energy regeneration.
  - **Vessel Fighter** (Yuji-style): permanent Strength I fists. Stand still on the ground; a ring under
    your crosshair fills, then flashes red. Punch while it flashes (and your attack is charged) for an
    **Umbral Strike** (Black Flash-style): big damage and knockback, costs 10 energy. Moving resets it.
- **Curse energy** bar, level and XP are shown bottom-left. Killing curses gives XP; levelling raises max
  energy and regeneration (max level 30).
- **Curses** (spawn in the dark, spawn eggs in creative):
  - Grade 4: Mire Crawler, Hollow Husk, Skitter Grub, Rot Hound
  - Grade 3: Dread Stalker (lunges), Rotmaw Brute (ground slam), Fume Wretch (slowing mist)
- Admin commands (op): `/jjkawait reset | tome | energy | level <n>`

## Status
Written and packaged but NOT compiled or tested in-game by the author. Report compile errors and they will be fixed.
