This mod adds invisible danger to Minecraft: **ionizing radiation**. You can't see it or hear it. You can only measure it.

## Features
- **Uranium ore** (Y −64 to 24, peaks around −20) and deepslate variant. Iron pickaxe, glows faintly.
- **Plutonium ore**: deepslate only (Y −64 to −24), rarer than diamonds, diamond pickaxe.
- **Lead ore**: common, the best radiation shield in the game.
- **Geiger counter**: random (Poisson) clicks like a real tube, plus a HUD with dose rate, total dose and a symptom bar.
- **Lead armor**: a full set blocks 85% of radiation.
- **Prussian Blue**: medicine that removes 0.75 Sv.
- **RTG**: fuel it with uranium (1 day) or plutonium (3 days) and every adjacent furnace burns without fuel. Comparator output. Keeps its fuel when broken.
- **Isotopia Handbook**: an in-game guide (press **U**) with 13 chapters and a live "Your Status" page that diagnoses your dose and tells you what to do.

## Radiation physics
- Inverse-square law: double the distance means a quarter of the dose.
- Block shielding along the line of sight: lead blocks 96%, heavy blocks 80%, stone 45%, water 30%.
- Carried uranium and plutonium irradiate you too.
- Symptoms at 0.5 / 1 / 2 / 3 / 4.5 Sv: nausea, weakness, lost hearts, wither. 6 Sv is lethal.
- Your body slowly repairs the dose when you are somewhere clean.

## Performance
Each chunk section tracks its own radioactive blocks, so the game never scans the world. A radiation check costs about 1–10 µs per player per second.

## Requirements
- Minecraft 26.3
- Fabric Loader 0.20.1+
- Fabric API
- Required on both client and server

## Installation
1. Install **Fabric Loader** for Minecraft **26.3** using the [Fabric Installer](https://fabricmc.net/use/installer/).
2. Download **[Fabric API](https://modrinth.com/mod/fabric-api)** for Minecraft 26.3.
3. Download **Isotopia** from the Versions tab.
4. Put both `.jar` files into your `mods` folder:
   - **Windows:** `%appdata%\.minecraft\mods`
   - **macOS:** `~/Library/Application Support/minecraft/mods`
   - **Linux:** `~/.minecraft/mods`
5. Open the Minecraft Launcher, select the **fabric-loader-26.3** profile and press **Play**.
6. You get the **Isotopia Handbook** on your first join. Press **U** at any time to open it.

**Servers:** put Isotopia and Fabric API into the server's `mods` folder. Every player who joins must have the mod installed too.

**Using a launcher?** In the Modrinth App, Prism Launcher or CurseForge, just search for **Isotopia** and click install. Fabric API is added automatically.

## Languages
- English
- Turkish

More languages are coming in future updates.
