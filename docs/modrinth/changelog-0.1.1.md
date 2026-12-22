## Isotopia 0.1.1 — Minecraft 26.3

Brings every fix from 0.2.0 to Minecraft 26.3.

### Changed
- **RTG decay never stops:** time that passes while the chunk is unloaded is now taken from the fuel. A broken RTG item still keeps its fuel.
- **Lead armor rebalanced:** helmet 2, chestplate 5, leggings 4, boots 1 (12 total; iron is 15), durability like iron, knockback resistance 0.1.
- **New textures** for the RTG, the handbook and lead armor.

### Fixed
- Dose rounding lost up to ~2.5% of the dose at low exposure.
- The handbook was lost on first join when the inventory was full; it now drops at the player's feet.
- Prussian Blue was consumed even with no dose to treat.
- Handbook texts updated to the new values.
