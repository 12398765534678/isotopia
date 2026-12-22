## Isotopia 0.1.0: First release

### Added
- **Uranium ore** and **deepslate uranium ore**: Y −64 to 24 (most common around −20), iron pickaxe, faint glow.
- **Plutonium ore** (deepslate only): Y −64 to −24, rarer than diamonds, diamond pickaxe.
- **Lead ore** and **deepslate lead ore**: Y −40 to 64, stone pickaxe.
- Raw materials, ingots and storage blocks for uranium, plutonium and lead (smelting and blasting supported).
- **Radiation system**:
  - Dose rate in mSv/s and accumulated dose in Sv.
  - Inverse-square falloff with an 8-block range.
  - Line-of-sight block shielding: lead 96%, heavy blocks 80%, solid blocks 45%, water 30%.
  - Radioactive items in your inventory irradiate you.
  - Chunk contamination.
- **Radiation sickness**: symptoms at 0.5, 1, 2, 3 and 4.5 Sv (nausea, weakness, hunger, max health loss, slowness, wither). The lethal dose is 6 Sv. Your body slowly recovers in clean areas.
- **Geiger counter**: random clicks like a real tube, plus a HUD showing dose rate, accumulated dose and a symptom bar.
- **Lead armor**: a full set blocks 85% of radiation.
- **Prussian Blue**: removes 0.75 Sv, 60-second cooldown.
- **RTG (Radioisotope Thermoelectric Generator)**:
  - Fuel it with uranium (1 day) or plutonium (3 days), up to 8 days.
  - Powers adjacent furnaces without fuel.
  - Comparator output shows the fuel level.
  - Keeps its fuel when broken.
- **Isotopia Handbook**: in-game guide with 13 chapters and a live "Your Status" page. Opens with **U**, and new players get one on first join.
- `/isotopia` commands for operators: `rate`, `dose`, `contamination`.
- English and Turkish translations.

### Performance
- Radioactive blocks are tracked per chunk section, so the world is never scanned. A radiation check costs about 1–10 µs per player per second.
- Network packets are only sent when values actually change.
