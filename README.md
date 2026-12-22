# Isotopia

Minecraft için Fabric radyasyon modu: uranyum, plütonyum ve kurşun cevherleri, gerçekçi doz modeli
(ters-kare kanunu, blok zırhlaması, kurşun zırh), Geiger sayacı, Prusya mavisi, RTG ve oyun içi el kitabı.

| Klasör | Minecraft | Mod sürümü | Fabric API |
|---|---|---|---|
| `mc26.4/` | 26.4 | 0.2.0 | 0.169.4+26.4 |
| `mc26.3/` | 26.3 | 0.1.1 | 0.166.2+26.3 |

## Derleme

Java 25 gerekir. İlgili klasörde:

```bash
./gradlew build          # jar: build/libs/, sunucu oyun testleri de koşar
./gradlew runGameTest    # yalnızca oyun testleri
./gradlew runClientGameTest   # istemci ekran görüntüsü testi (ekran ya da Xvfb gerekir)
```

## Klasörler

- `releases/` — yayınlanan jar'lar ve kurulum zip'leri (0.1.0, 0.1.1 → 26.3; 0.2.0 → 26.4)
- `mc26.4/tools/` — veri (`gen_data.py`), doku/ses (`gen_art.py`) ve el kitabı metni (`guide_text.py`) üreticileri.
  `mc26.4` klasöründe `python3 tools/<betik>.py` ile çalışır (Pillow gerekir). `gen_data.py` 26.4 cevher yapısını üretir;
  26.3 için `mc26.3`'teki `ore_lead.json` / `ore_uranium.json` elle korunur.
- `docs/` — Modrinth ikonu, doku şablonları, indirme sayfası, `docs/modrinth/` altında özet, açıklama ve changelog'lar

Copyright (c) 2026. All rights reserved. Bkz. `LICENSE`.
