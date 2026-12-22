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

Copyright (c) 2026. All rights reserved. Bkz. `LICENSE`.
