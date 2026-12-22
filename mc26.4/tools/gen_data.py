#!/usr/bin/env python3
"""Isotopia veri üreticisi: blockstate, model, item tanımı, loot table, tarif, tag, worldgen, dil.

Çalıştır:  python3 tools/gen_data.py   (proje kökünden)
"""
import json
import os

NS = "isotopia"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
ASSETS = os.path.join(ROOT, "assets", NS)
DATA = os.path.join(ROOT, "data")


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def a(*p):
    return os.path.join(ASSETS, *p)


def d(ns, *p):
    return os.path.join(DATA, ns, *p)


def ns(x):
    return f"{NS}:{x}"


# ---------------------------------------------------------------- assets: blocks

def ore_overlay_model(name, base_side, base_end):
    """Vanilla taş dokusunun üstüne şeffaf maden lekesi bindiren iki katmanlı model."""
    faces = ["down", "up", "north", "south", "west", "east"]

    def face(tex, f):
        return {"uv": [0, 0, 16, 16], "texture": tex, "cullface": f}

    base = {f: face("#end" if f in ("up", "down") else "#side", f) for f in faces}
    over = {f: face("#overlay", f) for f in faces}
    write(a("models", "block", f"{name}.json"), {
        "parent": "minecraft:block/block",
        "textures": {"particle": base_side, "side": base_side, "end": base_end,
                     "overlay": ns(f"block/{name}_overlay")},
        "elements": [
            {"from": [0, 0, 0], "to": [16, 16, 16], "faces": base},
            {"from": [0, 0, 0], "to": [16, 16, 16], "faces": over},
        ],
    })


def simple_blockstate(name):
    write(a("blockstates", f"{name}.json"), {"variants": {"": {"model": ns(f"block/{name}")}}})


def block_item_def(name, model=None):
    write(a("items", f"{name}.json"), {"model": {"type": "minecraft:model", "model": model or ns(f"block/{name}")}})


for name, side, end in [
    ("uranium_ore", "minecraft:block/stone", "minecraft:block/stone"),
    ("deepslate_uranium_ore", "minecraft:block/deepslate", "minecraft:block/deepslate_top"),
    ("deepslate_plutonium_ore", "minecraft:block/deepslate", "minecraft:block/deepslate_top"),
    ("lead_ore", "minecraft:block/stone", "minecraft:block/stone"),
    ("deepslate_lead_ore", "minecraft:block/deepslate", "minecraft:block/deepslate_top"),
]:
    ore_overlay_model(name, side, end)
    simple_blockstate(name)
    block_item_def(name)

for name in ["uranium_block", "plutonium_block", "lead_block"]:
    write(a("models", "block", f"{name}.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": ns(f"block/{name}")}})
    simple_blockstate(name)
    block_item_def(name)

for suffix, side in [("", "rtg_side"), ("_active", "rtg_side_active")]:
    write(a("models", "block", f"rtg{suffix}.json"), {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": ns("block/rtg_top"), "bottom": ns("block/rtg_bottom"), "side": ns(f"block/{side}")},
    })
write(a("blockstates", "rtg.json"), {"variants": {
    "active=false": {"model": ns("block/rtg")},
    "active=true": {"model": ns("block/rtg_active")},
}})
block_item_def("rtg")

# ---------------------------------------------------------------- assets: items
ITEMS = ["raw_uranium", "uranium_ingot", "raw_plutonium", "plutonium_ingot", "handbook", "raw_lead", "lead_ingot", "geiger_counter", "prussian_blue",
         "lead_helmet", "lead_chestplate", "lead_leggings", "lead_boots"]
for item in ITEMS:
    write(a("models", "item", f"{item}.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": ns(f"item/{item}")}})
    write(a("items", f"{item}.json"), {"model": {"type": "minecraft:model", "model": ns(f"item/{item}")}})

write(a("equipment", "lead.json"), {"layers": {
    "humanoid": [{"texture": ns("lead")}],
    "humanoid_baby": [{"texture": ns("lead")}],
    "humanoid_leggings": [{"texture": ns("lead")}],
}})

write(a("sounds.json"), {
    "item.geiger_counter.click": {
        "subtitle": "subtitles.isotopia.geiger_click",
        "sounds": [{"name": ns(f"geiger/click{i}"), "attenuation_distance": 8} for i in (1, 2, 3)],
    },
    "block.rtg.fuel": {
        "subtitle": "subtitles.isotopia.rtg_fuel",
        "sounds": [{"name": "minecraft:block.iron_trapdoor.close", "type": "event"}],
    },
})

# ---------------------------------------------------------------- lang
LANG = {
    "en_us": {
        "itemGroup.isotopia": "Isotopia",
        "block.isotopia.uranium_ore": "Uranium Ore",
        "block.isotopia.deepslate_uranium_ore": "Deepslate Uranium Ore",
        "block.isotopia.uranium_block": "Block of Uranium",
        "block.isotopia.deepslate_plutonium_ore": "Deepslate Plutonium Ore",
        "block.isotopia.plutonium_block": "Block of Plutonium",
        "item.isotopia.raw_plutonium": "Raw Plutonium",
        "item.isotopia.plutonium_ingot": "Plutonium Ingot",
        "tooltip.isotopia.rtg.empty": "Empty — right-click with Uranium or Plutonium Ingots",
        "tooltip.isotopia.rtg.fuel": "Fuel: %s days",
        "block.isotopia.lead_ore": "Lead Ore",
        "block.isotopia.deepslate_lead_ore": "Deepslate Lead Ore",
        "block.isotopia.lead_block": "Block of Lead",
        "block.isotopia.rtg": "Radioisotope Thermoelectric Generator",
        "item.isotopia.raw_uranium": "Raw Uranium",
        "item.isotopia.uranium_ingot": "Uranium Ingot",
        "item.isotopia.raw_lead": "Raw Lead",
        "item.isotopia.lead_ingot": "Lead Ingot",
        "item.isotopia.geiger_counter": "Geiger Counter",
        "item.isotopia.prussian_blue": "Prussian Blue",
        "item.isotopia.lead_helmet": "Lead Helmet",
        "item.isotopia.lead_chestplate": "Lead Chestplate",
        "item.isotopia.lead_leggings": "Lead Leggings",
        "item.isotopia.lead_boots": "Lead Boots",
        "tooltip.isotopia.radioactive": "☢ Radioactive",
        "tooltip.isotopia.radioactive.rate": "%s mSv/s per item",
        "tooltip.isotopia.geiger_counter": "Hold to measure dose rate",
        "tooltip.isotopia.prussian_blue": "Binds radionuclides: −0.75 Sv",
        "hud.isotopia.rate": "☢ %s",
        "hud.isotopia.dose": "Dose: %s Sv",
        "message.isotopia.dose.0": "You feel slightly nauseous... (0.5 Sv)",
        "message.isotopia.dose.1": "Mild radiation sickness: weakness and loss of appetite. (1 Sv)",
        "message.isotopia.dose.2": "Radiation sickness: your body is weakening. (2 Sv)",
        "message.isotopia.dose.3": "Severe radiation sickness! Get out and find Prussian Blue. (3 Sv)",
        "message.isotopia.dose.4": "Tissue damage! Your skin is burning. (4.5 Sv)",
        "message.isotopia.dose.5": "LETHAL DOSE. (6 Sv)",
        "message.isotopia.rtg.status": "RTG: %s days of decay heat left (%s%%)",
        "message.isotopia.rtg.empty": "RTG: empty — insert Uranium or Plutonium Ingots",
        "message.isotopia.rtg.full": "RTG: fuel chamber is full",
        "message.isotopia.prussian_blue.clean": "You have no radiation dose to treat",
        "death.attack.isotopia.radiation": "%1$s died of acute radiation syndrome",
        "death.attack.isotopia.radiation.player": "%1$s died of acute radiation syndrome while fighting %2$s",
        "subtitles.isotopia.geiger_click": "Geiger counter clicks",
        "subtitles.isotopia.rtg_fuel": "RTG fueled",
        "command.isotopia.rate": "Dose rate here: %s mSv/s",
        "command.isotopia.dose.get": "%s: dose %s Sv, rate %s mSv/s",
        "command.isotopia.dose.set": "Set dose of %s player(s) to %s Sv",
        "command.isotopia.contamination.get": "Chunk %s contamination: %s mSv/s",
        "command.isotopia.contamination.set": "Chunk %s contamination set to %s mSv/s",
    },
    "tr_tr": {
        "itemGroup.isotopia": "Isotopia",
        "block.isotopia.uranium_ore": "Uranyum Cevheri",
        "block.isotopia.deepslate_uranium_ore": "Kayrak Uranyum Cevheri",
        "block.isotopia.uranium_block": "Uranyum Bloğu",
        "block.isotopia.deepslate_plutonium_ore": "Kayrak Plütonyum Cevheri",
        "block.isotopia.plutonium_block": "Plütonyum Bloğu",
        "item.isotopia.raw_plutonium": "Ham Plütonyum",
        "item.isotopia.plutonium_ingot": "Plütonyum Külçesi",
        "tooltip.isotopia.rtg.empty": "Boş — Uranyum veya Plütonyum Külçesiyle sağ tıkla",
        "tooltip.isotopia.rtg.fuel": "Yakıt: %s gün",
        "block.isotopia.lead_ore": "Kurşun Cevheri",
        "block.isotopia.deepslate_lead_ore": "Kayrak Kurşun Cevheri",
        "block.isotopia.lead_block": "Kurşun Bloğu",
        "block.isotopia.rtg": "Radyoizotop Termoelektrik Jeneratör",
        "item.isotopia.raw_uranium": "Ham Uranyum",
        "item.isotopia.uranium_ingot": "Uranyum Külçesi",
        "item.isotopia.raw_lead": "Ham Kurşun",
        "item.isotopia.lead_ingot": "Kurşun Külçesi",
        "item.isotopia.geiger_counter": "Geiger Sayacı",
        "item.isotopia.prussian_blue": "Prusya Mavisi",
        "item.isotopia.lead_helmet": "Kurşun Miğfer",
        "item.isotopia.lead_chestplate": "Kurşun Göğüslük",
        "item.isotopia.lead_leggings": "Kurşun Tozluk",
        "item.isotopia.lead_boots": "Kurşun Çizme",
        "tooltip.isotopia.radioactive": "☢ Radyoaktif",
        "tooltip.isotopia.radioactive.rate": "Adet başına %s mSv/s",
        "tooltip.isotopia.geiger_counter": "Doz hızını ölçmek için elinde tut",
        "tooltip.isotopia.prussian_blue": "Radyonüklitleri bağlar: −0.75 Sv",
        "hud.isotopia.rate": "☢ %s",
        "hud.isotopia.dose": "Doz: %s Sv",
        "message.isotopia.dose.0": "Hafif bir mide bulantısı hissediyorsun... (0.5 Sv)",
        "message.isotopia.dose.1": "Hafif radyasyon hastalığı: halsizlik ve iştahsızlık. (1 Sv)",
        "message.isotopia.dose.2": "Radyasyon hastalığı: vücudun zayıflıyor. (2 Sv)",
        "message.isotopia.dose.3": "Ağır radyasyon hastalığı! Uzaklaş ve Prusya Mavisi bul. (3 Sv)",
        "message.isotopia.dose.4": "Doku hasarı! Derin yanıyor. (4.5 Sv)",
        "message.isotopia.dose.5": "ÖLÜMCÜL DOZ. (6 Sv)",
        "message.isotopia.rtg.status": "RTG: %s günlük bozunma ısısı kaldı (%%%s)",
        "message.isotopia.rtg.empty": "RTG: boş — Uranyum veya Plütonyum Külçesi koy",
        "message.isotopia.rtg.full": "RTG: yakıt haznesi dolu",
        "message.isotopia.prussian_blue.clean": "Tedavi edilecek bir radyasyon dozun yok",
        "death.attack.isotopia.radiation": "%1$s akut radyasyon sendromundan öldü",
        "death.attack.isotopia.radiation.player": "%1$s, %2$s ile savaşırken akut radyasyon sendromundan öldü",
        "subtitles.isotopia.geiger_click": "Geiger sayacı tıklıyor",
        "subtitles.isotopia.rtg_fuel": "RTG'ye yakıt kondu",
        "command.isotopia.rate": "Buradaki doz hızı: %s mSv/s",
        "command.isotopia.dose.get": "%s: doz %s Sv, hız %s mSv/s",
        "command.isotopia.dose.set": "%s oyuncunun dozu %s Sv yapıldı",
        "command.isotopia.contamination.get": "Chunk %s kirliliği: %s mSv/s",
        "command.isotopia.contamination.set": "Chunk %s kirliliği %s mSv/s yapıldı",
    },
}
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from guide_text import EN as GUIDE_EN, TR as GUIDE_TR  # noqa: E402

LANG["en_us"].update(GUIDE_EN)
LANG["tr_tr"].update(GUIDE_TR)
for code, entries in LANG.items():
    write(a("lang", f"{code}.json"), entries)

# ---------------------------------------------------------------- data: loot tables

def ore_loot(block, raw, count=None):
    # 26.x loot formatı: "modifier" (eski "functions") ve "condition" (eski "conditions").
    mods = []
    if count:
        mods.append({"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}})
    mods += [
        {"type": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
        {"type": "minecraft:explosion_decay"},
    ]
    write(d(NS, "loot_table", "blocks", f"{block}.json"), {
        "type": "minecraft:block",
        "random_sequence": ns(f"blocks/{block}"),
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "condition": "minecraft:tool/can_silk_touch", "name": ns(block)},
            {"type": "minecraft:item", "modifier": mods, "name": raw},
        ]}]}],
    })


def self_loot(block):
    write(d(NS, "loot_table", "blocks", f"{block}.json"), {
        "type": "minecraft:block",
        "random_sequence": ns(f"blocks/{block}"),
        "pools": [{"rolls": 1, "condition": {"type": "minecraft:survives_explosion"},
                   "entries": [{"type": "minecraft:item", "name": ns(block)}]}],
    })


ore_loot("uranium_ore", ns("raw_uranium"))
ore_loot("deepslate_uranium_ore", ns("raw_uranium"))
ore_loot("deepslate_plutonium_ore", ns("raw_plutonium"))
ore_loot("lead_ore", ns("raw_lead"), (1, 2))
ore_loot("deepslate_lead_ore", ns("raw_lead"), (1, 2))
for b in ["uranium_block", "plutonium_block", "lead_block"]:
    self_loot(b)

# RTG: yakıt item'da kalsın (block entity -> isotopia:rtg_fuel bileşeni)
write(d(NS, "loot_table", "blocks", "rtg.json"), {
    "type": "minecraft:block",
    "random_sequence": ns("blocks/rtg"),
    "pools": [{"rolls": 1, "condition": {"type": "minecraft:survives_explosion"},
               "entries": [{"type": "minecraft:item", "name": ns("rtg"),
                            "modifier": {"type": "minecraft:copy_components", "source": "block_entity",
                                         "include": [ns("rtg_fuel")]}}]}],
})

# ---------------------------------------------------------------- data: recipes
R = lambda name: d(NS, "recipe", f"{name}.json")


def cook(name, ingredient, result, xp, group):
    for kind in ("smelting", "blasting"):
        write(R(f"{name}_from_{kind}"), {"type": f"minecraft:{kind}", "cookingtime": 200 if kind == "smelting" else 100,
                                         "experience": xp, "group": group, "ingredient": ingredient, "result": {"id": result}})


cook("uranium_ingot_raw", ns("raw_uranium"), ns("uranium_ingot"), 1.0, "uranium_ingot")
cook("uranium_ingot_ore", ns("uranium_ore"), ns("uranium_ingot"), 1.0, "uranium_ingot")
cook("uranium_ingot_deepslate_ore", ns("deepslate_uranium_ore"), ns("uranium_ingot"), 1.0, "uranium_ingot")
cook("plutonium_ingot_raw", ns("raw_plutonium"), ns("plutonium_ingot"), 2.0, "plutonium_ingot")
cook("plutonium_ingot_deepslate_ore", ns("deepslate_plutonium_ore"), ns("plutonium_ingot"), 2.0, "plutonium_ingot")
cook("lead_ingot_raw", ns("raw_lead"), ns("lead_ingot"), 0.5, "lead_ingot")
cook("lead_ingot_ore", ns("lead_ore"), ns("lead_ingot"), 0.5, "lead_ingot")
cook("lead_ingot_deepslate_ore", ns("deepslate_lead_ore"), ns("lead_ingot"), 0.5, "lead_ingot")


def shaped(name, pattern, key, result, count=1, category="misc"):
    write(R(name), {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
                    "result": {"id": result, "count": count}})


def shapeless(name, ingredients, result, count=1, category="misc"):
    write(R(name), {"type": "minecraft:crafting_shapeless", "category": category, "ingredients": ingredients,
                    "result": {"id": result, "count": count}})


for metal in ["uranium", "plutonium", "lead"]:
    shaped(f"{metal}_block", ["###", "###", "###"], {"#": ns(f"{metal}_ingot")}, ns(f"{metal}_block"), category="building")
    shapeless(f"{metal}_ingot_from_block", [ns(f"{metal}_block")], ns(f"{metal}_ingot"), 9)

L = {"X": ns("lead_ingot")}
shaped("lead_helmet", ["XXX", "X X"], L, ns("lead_helmet"), category="equipment")
shaped("lead_chestplate", ["X X", "XXX", "XXX"], L, ns("lead_chestplate"), category="equipment")
shaped("lead_leggings", ["XXX", "X X", "X X"], L, ns("lead_leggings"), category="equipment")
shaped("lead_boots", ["X X", "X X"], L, ns("lead_boots"), category="equipment")

shaped("geiger_counter", [" G ", "CRC", "CIC"],
       {"G": "minecraft:glass_pane", "C": "minecraft:copper_ingot", "R": "minecraft:redstone", "I": "minecraft:iron_ingot"},
       ns("geiger_counter"), category="equipment")
shaped("rtg", ["LIL", "CUC", "LRL"],
       {"L": ns("lead_ingot"), "I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot",
        "U": ns("uranium_ingot"), "R": "minecraft:redstone"}, ns("rtg"))
shapeless("handbook", ["minecraft:book", ns("lead_ingot")], ns("handbook"))
shapeless("prussian_blue", ["minecraft:blue_dye", "minecraft:iron_nugget", "minecraft:iron_nugget", "minecraft:glass_bottle"],
          ns("prussian_blue"), 2)

# ---------------------------------------------------------------- data: tags


def tag(namespace, kind, name, values):
    write(d(namespace, "tags", kind, f"{name}.json"), {"replace": False, "values": values})


ALL_BLOCKS = ["uranium_ore", "deepslate_uranium_ore", "uranium_block", "deepslate_plutonium_ore", "plutonium_block", "lead_ore", "deepslate_lead_ore", "lead_block", "rtg"]
tag("minecraft", "block", "mineable/pickaxe", [ns(b) for b in ALL_BLOCKS])
tag("minecraft", "block", "needs_iron_tool", [ns(b) for b in ["uranium_ore", "deepslate_uranium_ore", "uranium_block"]])
tag("minecraft", "block", "needs_diamond_tool", [ns("deepslate_plutonium_ore"), ns("plutonium_block")])
tag("minecraft", "block", "needs_stone_tool", [ns(b) for b in ["lead_ore", "deepslate_lead_ore", "lead_block", "rtg"]])
tag(NS, "block", "heavy_shielding", ["minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:iron_block",
                                     "minecraft:netherite_block", "minecraft:reinforced_deepslate", "minecraft:gold_block"])
tag("c", "block", "ores/uranium", [ns("uranium_ore"), ns("deepslate_uranium_ore")])
tag("c", "block", "ores/plutonium", [ns("deepslate_plutonium_ore")])
tag("c", "block", "storage_blocks/plutonium", [ns("plutonium_block")])
tag("c", "block", "ores/lead", [ns("lead_ore"), ns("deepslate_lead_ore")])
tag("c", "block", "storage_blocks/uranium", [ns("uranium_block")])
tag("c", "block", "storage_blocks/lead", [ns("lead_block")])

tag(NS, "item", "repairs_lead_armor", [ns("lead_ingot")])
tag("minecraft", "item", "head_armor", [ns("lead_helmet")])
tag("minecraft", "item", "chest_armor", [ns("lead_chestplate")])
tag("minecraft", "item", "leg_armor", [ns("lead_leggings")])
tag("minecraft", "item", "foot_armor", [ns("lead_boots")])
tag("c", "item", "ores/uranium", [ns("uranium_ore"), ns("deepslate_uranium_ore")])
tag("c", "item", "ores/plutonium", [ns("deepslate_plutonium_ore")])
tag("c", "item", "ingots/plutonium", [ns("plutonium_ingot")])
tag("c", "item", "raw_materials/plutonium", [ns("raw_plutonium")])
tag("c", "item", "storage_blocks/plutonium", [ns("plutonium_block")])
tag("c", "item", "ores/lead", [ns("lead_ore"), ns("deepslate_lead_ore")])
tag("c", "item", "ingots/uranium", [ns("uranium_ingot")])
tag("c", "item", "ingots/lead", [ns("lead_ingot")])
tag("c", "item", "raw_materials/uranium", [ns("raw_uranium")])
tag("c", "item", "raw_materials/lead", [ns("raw_lead")])
tag("c", "item", "storage_blocks/uranium", [ns("uranium_block")])
tag("c", "item", "storage_blocks/lead", [ns("lead_block")])

write(d(NS, "damage_type", "radiation.json"), {"message_id": "isotopia.radiation", "exhaustion": 0.0, "scaling": "never"})
for t in ["bypasses_armor", "bypasses_shield", "no_knockback", "no_impact", "bypasses_cooldown"]:
    tag("minecraft", "damage_type", t, [ns("radiation")])

# ---------------------------------------------------------------- data: worldgen


def ore_feature(name, stone_block, deep_block, size, air_discard):
    """26.4 vanilla yapısı: taş/kayrak koşulsuz; tuff (height_specific) Y>=4'te taş, altında kayrak versiyonu."""
    tag = lambda t: {"predicate_type": "minecraft:tag_match", "tag": t}
    write(d(NS, "worldgen", "feature", f"{name}.json"), {
        "type": "minecraft:ore", "size": size, "discard_chance_on_air_exposure": air_discard,
        "targets": [
            {"state": stone_block, "target": tag("minecraft:stone_ore_replaceables")},
            {"state": deep_block, "target": tag("minecraft:deepslate_ore_replaceables")},
            {"state": stone_block, "target": {"predicate_type": "minecraft:all_of", "rules": [
                {"predicate_type": "minecraft:height_match", "min_inclusive": 4, "max_inclusive": 2031},
                tag("minecraft:height_specific_ore_replaceables")]}},
            {"state": deep_block, "target": tag("minecraft:height_specific_ore_replaceables")},
        ],
    })


ore_feature("ore_uranium", ns("uranium_ore"), ns("deepslate_uranium_ore"), 5, 0.5)

# Plütonyum sadece kayrakta: tek hedef.
write(d(NS, "worldgen", "feature", "ore_plutonium.json"), {
    "type": "minecraft:ore", "size": 3, "discard_chance_on_air_exposure": 0.5,
    "targets": [{"state": ns("deepslate_plutonium_ore"),
                 "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}}],
})
write(d(NS, "worldgen", "placed_feature", "ore_plutonium.json"), {"feature": ns("ore_plutonium"), "placement": [
    {"type": "minecraft:count", "count": 2}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                                                  "min_inclusive": {"absolute": -64}, "max_inclusive": {"absolute": -24}}},
    {"type": "minecraft:biome"}]})
ore_feature("ore_lead", ns("lead_ore"), ns("deepslate_lead_ore"), 9, 0.0)

write(d(NS, "worldgen", "placed_feature", "ore_uranium.json"), {"feature": ns("ore_uranium"), "placement": [
    {"type": "minecraft:count", "count": 4}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid",
                                                  "min_inclusive": {"absolute": -64}, "max_inclusive": {"absolute": 24}}},
    {"type": "minecraft:biome"}]})
write(d(NS, "worldgen", "placed_feature", "ore_lead.json"), {"feature": ns("ore_lead"), "placement": [
    {"type": "minecraft:count", "count": 8}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                                                  "min_inclusive": {"absolute": -40}, "max_inclusive": {"absolute": 64}}},
    {"type": "minecraft:biome"}]})

print("data ok")
