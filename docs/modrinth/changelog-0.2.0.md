## Isotopia 0.2.0 — Minecraft 26.4

### Changed
- **Updated to Minecraft 26.4** (Fabric Loader 0.20.1+, Fabric API 0.169.4+26.4). This version does not run on 26.3; use 0.1.0 there.
- **Ore generation follows 26.4's vanilla ore rules:** inside tuff, uranium and lead ores now generate as the stone variant above Y 4 and as the deepslate variant below, like vanilla ores.
- **RTG decay never stops:** fuel now also decays while you are away and the chunk is unloaded. A broken RTG in item form keeps its fuel.
- **Lead armor rebalanced:** it was stronger than iron. Now 2/5/4/1 armor (total 12, iron is 15), no toughness, iron's durability; knockback resistance 0.1 unchanged. Radiation protection (85% for a full set) is unchanged.
- **New textures:** RTG hazard plate, handbook cover and worn lead armor (rivets, chest hazard plate, belt, knee plates, boot caps).

### Fixed
- Radiation dose built up to ~2.5% too slowly at low exposure because of rounding.
- The handbook was lost on first join when the inventory was full; it is now dropped at your feet.
- Prussian Blue was consumed and started its cooldown even with no dose; it now refuses and tells you.
- Handbook texts updated to match the changes above.
