"""El kitabı metinleri (tr_tr + en_us). gen_data.py tarafından dil dosyalarına yazılır.

Biçim: "# " başlık, "• " madde, "  " (iki boşluk) gri not, boş satır paragraf arası, § renk kodları.
"""

TR = {
    "guide.isotopia.title": "☢ Isotopia El Kitabı",
    "guide.isotopia.footer": "Tekerlek: kaydır · Sayfa ↑/↓: bölüm · U/Esc: kapat",
    "key.isotopia.handbook": "Isotopia El Kitabı",
    "key.category.isotopia.main": "Isotopia",
    "item.isotopia.handbook": "Isotopia El Kitabı",

    # ---------------------------------------------------------------- canlı durum
    "guide.isotopia.status.title": "Durumun",
    "guide.isotopia.status.h_now": "# Şu an",
    "guide.isotopia.status.rate": "Doz hızı: §e%s",
    "guide.isotopia.status.dose": "Birikmiş doz: §e%s Sv",
    "guide.isotopia.status.armor": "Kurşun zırh parçası: §e%s/4",
    "guide.isotopia.status.h_stage": "# Teşhis",
    "guide.isotopia.status.h_forecast": "# Tahmin",
    "guide.isotopia.status.next": "Bu hızla §6%s Sv§r eşiğine §c%s§r içinde ulaşırsın.",
    "guide.isotopia.status.lethal": "Bu hızla ölümcül doza (6 Sv) §c%s§r kaldı.",
    "guide.isotopia.status.recover": "Vücudun onarıyor: tamamen temizlenmen §a%s§r sürer.",
    "guide.isotopia.status.clean": "§aTemizsin.§r Birikmiş doz yok.",
    "guide.isotopia.status.h_advice": "# Ne yapmalısın?",
    "guide.isotopia.time.s": "%s sn",
    "guide.isotopia.time.m": "%s dk %s sn",
    "guide.isotopia.time.h": "%s sa %s dk",
    "guide.isotopia.stage.0": "§aSağlıklı.§r Belirti yok. 0.5 Sv'nin altında vücudun her şeyi tolere eder.",
    "guide.isotopia.stage.1": "§e0.5 Sv+ — Hafif maruziyet.§r Ara sıra mide bulantısı. Henüz kalıcı etki yok.",
    "guide.isotopia.stage.2": "§e1 Sv+ — Hafif radyasyon hastalığı.§r Halsizlik (Zayıflık) ve iştahsızlık (Açlık).",
    "guide.isotopia.stage.3": "§62 Sv+ — Radyasyon hastalığı.§r Maksimum canın 2 kalp düştü. Kan hücrelerin azalıyor.",
    "guide.isotopia.stage.4": "§63 Sv+ — Ağır radyasyon hastalığı.§r −4 kalp, Yavaşlık, güçlü Zayıflık, sık bulantı.",
    "guide.isotopia.stage.5": "§c4.5 Sv+ — Doku hasarı.§r −6 kalp ve dönemsel Wither. Acilen tedavi ve temiz bölge gerek.",
    "guide.isotopia.stage.6": "§4§l6 Sv+ — ÖLÜMCÜL DOZ.§r Her saniye hasar alıyorsun. Hemen Prusya Mavisi kullan!",
    "guide.isotopia.advice.safe": "• Ortam güvenli. Doz hızı onarım eşiğinin (20 µSv/s) altında, vücudun dozu yavaşça siliyor.",
    "guide.isotopia.advice.elevated": "• Doz hızı yüksek ama acil değil. Onarım §cdurdu§r. Kaynağı bul (Geiger) ve aranı aç veya araya blok koy.",
    "guide.isotopia.advice.high": "• §6Yüksek radyasyon.§r Kaynağa çok yakınsın ya da envanterinde çok uranyum var. Uzaklaş veya kurşunla zırhlan.",
    "guide.isotopia.advice.danger": "• §c§lTEHLİKE.§r Dakikalar içinde hasta olursun. Hemen bölgeyi terk et!",
    "guide.isotopia.advice.medicine": "• Dozun yüksek: §9Prusya Mavisi§r iç (−0.75 Sv, 60 sn bekleme). Sonra temiz bir yerde dinlen.",
    "guide.isotopia.advice.armor": "• Tam kurşun zırh radyasyonun %85'ini keser. Eksik parçalarını tamamla.",

    # ---------------------------------------------------------------- yol haritası
    "guide.isotopia.roadmap.title": "Yol Haritası",
    "guide.isotopia.roadmap.body": """Isotopia, Minecraft'a görünmez bir tehlike ekler: §eiyonlaştırıcı radyasyon§r. Göremezsin, duyamazsın; sadece ölçebilirsin. Bu rehber seni ilk kazmadan plütonyum RTG'sine kadar adım adım götürür.

# 1. Kurşun bul
• Kurşun cevheri Y §e−40 ile 64§r arasında, demir kadar yaygın. Mavi-gri lekeli taş.
• §eTaş kazma§r yeter. 1-2 ham kurşun düşer, Servet artırır.
• Ham kurşunu fırında erit → kurşun külçesi.
  İlk hedef: en az 24 külçe (zırh + Geiger + yedek).

# 2. Geiger sayacı yap
• Tarif: üstte cam panel, ortada bakır–kızıltaş–bakır, altta bakır–demir–bakır.
• Elinde tut: tıklamalar ve sol üstte doz paneli çıkar. Bu, radyasyonu "görmenin" tek yolu.

# 3. Kurşun zırh giy
• Demir zırh desenleriyle kurşun külçesinden yapılır.
• Tam set radyasyonun §a%85§r'ini keser. Kurşun yumuşak bir metal: hasara karşı demirden biraz zayıf, ama ağır olduğu için geri tepmeye dirençli.

# 4. Uranyum ara
• Uranyum Y §e24'ün altında§r, en çok derinlerde. Sarı-yeşil, hafif parlayan lekeler.
• §eDemir kazma§r gerekir. Geiger'ı elinde tutarak kaz: tık sıklığı arttıkça yaklaşıyorsun.
• Cevherin kendisi radyasyon yayar. Bir damarın dibinde uzun süre durma.

# 5. Prusya Mavisi stokla
• Mavi boya + 2 demir parçacığı + cam şişe → 2 adet.
• Acil durum ilacın: dozu 0.75 Sv düşürür.

# 6. Uranyumu işle ve sakla
• Ham uranyumu erit → uranyum külçesi. 9 külçe = uranyum bloğu.
• §cDikkat:§r envanterde taşınan her uranyum seni ışınlar. 64 külçe ≈ 3.2 mSv/s!
• Depoyu evinden uzağa kur ve sandığı §ekurşun bloklarıyla§r çevrele.

# 7. RTG kur
• Kurşun, demir, bakır, uranyum külçesi ve kızıltaşla yapılır.
• Uranyum külçesiyle besle: bitişiğindeki fırınlar yakıtsız yanar. Sınırsız ve sessiz ısı.

# 8. Plütonyum
• En derin kayrakta (Y −64 ile −24), çok nadir. §bElmas kazma§r gerekir.
• Uranyumdan 2-3 kat güçlü ışınlar. RTG'de 3 kat uzun yanar.
  Ayrıntılar için "Plütonyum" bölümüne bak.""",

    # ---------------------------------------------------------------- madenler
    "guide.isotopia.ores.title": "Madenler",
    "guide.isotopia.ores.body": """Isotopia dünyaya üç yeni cevher ekler. Hepsi sadece Overworld'de, normal madenlerle aynı aşamada oluşur.

# Uranyum Cevheri
• Yükseklik: dünyanın dibinden Y §e24§r'e kadar, en yoğun Y −20 civarı (yamuk dağılım).
• Sıklık: chunk başına 4 deneme, damar boyutu 5. Havaya açık yüzeyde %50 silinir, yani mağara duvarlarında az, kayanın içinde çok.
• Görünüm: sarı-yeşil lekeler, ışık seviyesi 3 (karanlıkta hafif parlar).
• Alet: §edemir kazma§r veya üstü.
• Düşen: 1 ham uranyum (Servet ile artar), 1-3 XP. İpeksi dokunuş: cevherin kendisi.
• Radyasyon: 1 m'de §60.35 mSv/s§r.
• Kayrak altında: Kayrak Uranyum Cevheri (aynı özellik, daha sert).

# Plütonyum Cevheri (sadece kayrak)
• Yükseklik: Y §e−64 ile −24§r (düz dağılım).
• Sıklık: chunk başına 2 deneme, damar boyutu 3, havaya açık yüzeyde %50 silinir. Elmastan nadir.
• Görünüm: kızıl-turuncu lekeler, ışık seviyesi 5.
• Alet: §belmas kazma§r veya üstü.
• Düşen: 1 ham plütonyum, 3-7 XP.
• Radyasyon: 1 m'de §c0.9 mSv/s§r.

# Kurşun Cevheri
• Yükseklik: Y §e−40 ile 64§r (düz dağılım). Chunk başına 8 deneme, damar 9.
• Alet: §7taş kazma§r veya üstü.
• Düşen: 1-2 ham kurşun (Servet ile artar).
• Radyasyon yaymaz. Tam tersine, kurşun bloğu radyasyonun en iyi kalkanıdır.

# Arama taktiği
• Uranyum için Y −20 civarında §edal madenciliği§r yap, Geiger elinde olsun.
• Cevherler duvarın içindeyse taş ışını keser: Geiger zayıf tıklar. Bir blok kazınca tık sesi birden artarsa damar hemen arkadadır.
• Plütonyum, uranyumun 2.5 katı güçlü olduğu için daha uzaktan duyulur.""",

    # ---------------------------------------------------------------- plütonyum
    "guide.isotopia.plutonium.title": "Plütonyum",
    "guide.isotopia.plutonium.body": """Gerçek dünyada plütonyum neredeyse tamamen yapaydır: reaktörlerde uranyum-238'in nötron yakalamasıyla oluşur. Doğada uranyum cevherlerinde sadece iz miktarda bulunur. Isotopia'da derinlerde, yüksek basınç ve doğal nötron akısıyla oluşmuş nadir bir cevher olarak bulunur.

# Neden değerli?
• §6RTG yakıtı:§r 1 plütonyum külçesi = §e3 gün§r ısı (uranyum 1 gün). Gerçek RTG'ler (Voyager, Curiosity, Perseverance) da Pu-238 kullanır.
• Yoğunluk: 1 plütonyum bloğu tek başına 1 m'de §c12 mSv/s§r yayar. Dekoratif kullanma!

# Radyasyon değerleri
• Cevher: 0.9 mSv/s (1 m)
• Ham plütonyum: 0.08 mSv/s / adet (envanterde)
• Plütonyum külçesi: 0.12 mSv/s / adet
• Plütonyum bloğu: 12 mSv/s (yerleştirilmiş), 1.1 mSv/s (envanterde)

# Güvenli taşıma
• 16 külçe = 1.9 mSv/s. Tam kurşun zırhla 0.29 mSv/s olur, yani yaklaşık 3.5 saatte 3 Sv. Taşırken zırh şart.
• En iyisi: hemen RTG'ye koy. RTG'nin kurşun gövdesi radyasyonun çoğunu tutar (aktifken 1.2 mSv/s).""",

    # ---------------------------------------------------------------- fizik
    "guide.isotopia.physics.title": "Radyasyon Fiziği",
    "guide.isotopia.physics.body": """Isotopia'daki radyasyon basitleştirilmiş ama gerçek fiziğe dayanır. Bunu anlamak, hayatta kalmanın anahtarıdır.

# Birimler
• §eSievert (Sv):§r vücudun aldığı biyolojik etkili doz. 1 Sv = 1000 mSv = 1.000.000 µSv.
• §eDoz hızı (mSv/s):§r saniyede aldığın doz. Geiger bunu gösterir.
• Oyun hızlandırılmıştır: gerçekte 1 Sv için yıllar gerekebilir, burada dakikalar yeter.

# Ters-kare kanunu
Bir kaynağın etkisi mesafenin karesiyle azalır:
• Uranyum bloğu (5 mSv/s @ 1 m):
  1 m → 5.0  ·  2 m → 1.25  ·  4 m → 0.31  ·  8 m → 0.08 mSv/s
• Mesafeyi iki katına çıkar → doz dörtte bire iner. §aEn ucuz korunma yöntemi uzaklaşmaktır.§r
• Kaynaklar §e8 blok§r yarıçapında hesaplanır; daha uzağı ihmal edilir.

# Zırhlama (blok kalkanları)
Kaynaktan vücuduna çekilen düz çizginin geçtiği her blok ışını zayıflatır. Etkiler çarpılarak birikir:
• §7Kurşun bloğu:§r %96 keser (×0.04)
• §8Ağır bloklar§r (obsidyen, ağlayan obsidyen, demir/altın/netherit bloğu, güçlendirilmiş kayrak): %80 keser
• Diğer katı opak bloklar (taş, toprak, tahta...): %45 keser
• Su: %30 keser
• Hava, cam, yapraklar: hiç kesmez
  Örnek: 2 taş bloğu = ×0.55×0.55 = %30 geçer. 1 kurşun = %4 geçer.

# Envanterdeki kaynaklar
Taşıdığın her radyoaktif eşya doğrudan seni ışınlar (mesafe ~0):
• Uranyum cevheri 0.02 · ham 0.03 · külçe 0.05 · blok 0.45 mSv/s (adet başına)
• Plütonyum cevheri 0.05 · ham 0.08 · külçe 0.12 · blok 1.1
• Yakıtlı RTG item'ı: 0.15

# Kirlenmiş bölgeler
Bazı chunk'lar kalıcı olarak kirlenebilir (ileride reaktör kazaları). O chunk'taki herkes bu ek doz hızını alır, blok kalkanı işe yaramaz. Sadece zırh ve uzaklaşmak korur.

# Toplam
Doz hızı = (bloklar + envanter + kirlilik) × zırh geçirgenliği. Saniyede bir hesaplanır.""",

    # ---------------------------------------------------------------- doz
    "guide.isotopia.dose.title": "Doz ve Belirtiler",
    "guide.isotopia.dose.body": """Aldığın her doz birikir. Belirtiler toplam (birikimli) doza göre ortaya çıkar, anlık hıza göre değil.

# Eşikler
• §a0 – 0.5 Sv:§r belirti yok.
• §e0.5 Sv:§r ara sıra mide bulantısı (ekran dalgalanır).
• §e1 Sv:§r Zayıflık I + Açlık. Daha az hasar verir, daha hızlı acıkırsın.
• §62 Sv:§r maksimum can §c−2 kalp§r.
• §63 Sv:§r −4 kalp, Yavaşlık, Zayıflık II, sık bulantı.
• §c4.5 Sv:§r −6 kalp, dönemsel Wither (doku hasarı).
• §4§l6 Sv:§r ölümcül. Her saniye 1 kalp radyasyon hasarı; zırh ve kalkan bunu engellemez.
  Her eşiği geçtiğinde sohbete renkli bir uyarı düşer.

# Vücudun kendini onarması
• Doz hızın §a20 µSv/s§r'nin altındaysa vücudun saniyede §a0.2 mSv§r onarır.
• 1 Sv'yi temizlemek ≈ 83 dakika (gerçek zaman). 3 Sv ≈ 4 saat.
• Radyasyonlu bir ortamda §conarım durur§r. Temiz bir yerde dinlenmen gerekir.

# Ölüm
• Ölünce doz sıfırlanır (yeni vücut).
• Ölüm mesajı: "akut radyasyon sendromundan öldü".

# Yaratıcı ve izleyici modu
• Doz birikmez, belirti olmaz. Geiger yine de doğru ölçer (test için ideal).""",

    # ---------------------------------------------------------------- geiger
    "guide.isotopia.geiger.title": "Geiger Sayacı",
    "guide.isotopia.geiger.body": """Geiger-Müller tüpü, içinden geçen her parçacıkta küçük bir elektrik deşarjı yapar: "tık". Sayaç ana elinde veya ikinci elinde olduğu sürece çalışır.

# Sesi okumak
• Tıklar §erastgele§r gelir (Poisson dağılımı), tıpkı gerçek bozunma gibi. Düzenli ritim bekleme.
• Ortalama: 0.35 tık/s arka plan + doz hızının mSv/s başına 55 tık/s.
  0.05 mSv/s ≈ 3 tık/s · 0.35 ≈ 20 tık/s · 2 ≈ 110 tık/s (cızırtı)
• Çok yüksek hızda tıklar birbirine karışıp yüksek sesli bir hışırtıya döner. Bu kaçma sinyalidir.

# Paneli okumak
• §e1. satır:§r anlık doz hızı (µSv/s veya mSv/s). İğne ataleti için yumuşatılmıştır.
• Renk: §ayeşil§r < 20 µSv/s (güvenli, onarım çalışır) · §esarı§r < 0.3 · §6turuncu§r < 2 · §ckırmızı§r ≥ 2 mSv/s
• §e2. satır:§r birikmiş dozun (Sv).
• §eÇubuk:§r 0'dan 6 Sv'ye (ölümcül) dolar. Siyah çentikler belirti eşikleridir.

# Kaynak bulma (üçgenleme)
• Bir yöne 3-4 blok yürü. Tık artıyorsa doğru yöndesin.
• Hız 2 katına çıktıysa kaynağa olan mesafe ≈ %30 azaldı (ters-kare).
• Yukarı/aşağı da dene: cevherler genelde altındadır.
• Bir blok kazınca hız aniden artıyorsa, o blok kalkan görevi görüyordu ve kaynak hemen arkasında.""",

    # ---------------------------------------------------------------- korunma
    "guide.isotopia.protection.title": "Korunma",
    "guide.isotopia.protection.body": """Üç altın kural (gerçek radyasyon güvenliği de böyledir): §eSÜRE, MESAFE, KALKAN.§r

# 1. Süre
Doz = hız × süre. Kaynağın yanında ne kadar az durursan o kadar az alırsın. Damarı kaz, hemen uzaklaş.

# 2. Mesafe
Ters-kare kanunu: 2 kat uzak = 4 kat az doz. Uranyum deposunu üssünden en az 8 blok uzağa koy; 8 blok ötesi hesaplanmaz.

# 3. Kalkan
• §7Kurşun bloğu:§r tek blok %96 keser. Depo duvarları için ideal.
• Ağır bloklar (obsidyen, demir bloğu...): %80.
• Taş/toprak: %45. Üç kat taş ≈ %83 keser.

# Kurşun zırh
Her parça kendi oranını keser, set toplamı:
• Miğfer %15 · Göğüslük %35 · Tozluk %25 · Çizme %10 → §atam set %85§r
• Zırh değerleri: miğfer 2, göğüslük 5, tozluk 4, çizme 1 (toplam 12; demir 15), dayanıklılık demirle aynı, geri tepme direnci 0.1.
• Kurşun külçesiyle örste onarılır.
  Zırh her şeyi (bloklar, envanter, kirlilik) aynı oranda azaltır.

# Güvenli depo tasarımı
• Sandığı her yönden kurşun bloklarıyla çevrele (altı ve üstü dahil).
• Erişim için bir kurşun bloğunu kapı gibi kullan ya da depoya uzaktan hunilerle besle.
• Kontrol: depo kapalıyken yanında Geiger yeşil göstermeli.""",

    # ---------------------------------------------------------------- ilaç
    "guide.isotopia.medicine.title": "Prusya Mavisi",
    "guide.isotopia.medicine.body": """Prusya Mavisi (demir(III) heksasiyanoferrat), gerçekte de radyoaktif sezyum ve talyum zehirlenmesinde kullanılan bir ilaçtır. Bağırsakta radyonüklitleri bağlayıp vücuttan atılmalarını sağlar.

# Kullanım
• Elinde tut, sağ tıkla.
• Etki: birikmiş dozu §a0.75 Sv§r düşürür (anında).
• Bekleme süresi: §e60 saniye§r.
• Yığın: 16.

# Tarif (şekilsiz)
• Mavi boya + demir parçacığı + demir parçacığı + cam şişe → §e2 adet§r

# Strateji
• 3 Sv'yi geçtiysen (−4 kalp) bir tane iç, temiz bir alana git, sonra gerekirse bir tane daha.
• Ölümcül eşikte (6 Sv) bir doz seni 5.25 Sv'ye indirir; her saniye gelen hasar durur.
• İlaç dozu siler ama §cradyasyonlu ortamda kalırsan yeniden birikir§r. Önce uzaklaş.""",

    # ---------------------------------------------------------------- rtg
    "guide.isotopia.rtg.title": "RTG Jeneratörü",
    "guide.isotopia.rtg.body": """Radyoizotop Termoelektrik Jeneratör, radyoaktif bozunmanın açığa çıkardığı ısıyı kullanır. Hareketli parçası yoktur, sessizdir ve yıllarca çalışır. Uzay sondalarının güç kaynağıdır.

# Tarif
  K D K
  B U B
  K R K
• K = kurşun külçesi, D = demir külçesi, B = bakır külçesi, U = uranyum külçesi, R = kızıltaş

# Yakıt
• Elinde külçeyle RTG'ye sağ tıkla:
  Uranyum külçesi → §e1 gün§r (24000 tick, 20 dk)
  Plütonyum külçesi → §63 gün§r (72000 tick, 60 dk)
• Kapasite: en fazla §e8 gün§r. Dolu ise "yakıt haznesi dolu" der.
• Boş elle sağ tık: kalan gün ve doluluk yüzdesi.

# Ne yapar?
• §eAltı yüzünden§r bitişik her fırını (normal, yüksek fırın, tütsüleme) yakıtsız yakar.
• Fırının pişirme hızı normaldir; sadece yakıt gerekmez.
• §cBozunma durmaz:§r fırın boşta olsa bile, sen uzaktayken (chunk yüklü değilken) bile yakıt azalır. Fizik budur. Sadece RTG kırılıp item halindeyken süre sayılmaz.
• Çalışırken ışık 9 yayar, yanları yeşil parlar.

# Kızıltaş
• Karşılaştırıcı (comparator) çıkışı: yakıt doluluğu 0–15. Yakıt bitince otomatik uyarı veya besleme devresi kurabilirsin.

# Kırmak
• RTG'yi kırınca §ayakıt item'ın içinde kalır§r. Taşıyıp başka yere koyabilirsin; ipucunda kalan gün yazar.
• Yakıtlı RTG item'ı envanterde 0.15 mSv/s yayar.
• Patlamalara dayanıklıdır (12).

# Radyasyon
• Aktif RTG 1 m'de 1.2 mSv/s yayar. Kurşun gövde çoğunu tutar ama hepsini değil.
• Fırın odasını oturma alanından ayır veya araya bir kurşun bloğu koy.""",

    # ---------------------------------------------------------------- tarifler
    "guide.isotopia.recipes.title": "Tarifler",
    "guide.isotopia.recipes.body": """# Eritme (fırın veya yüksek fırın)
• Ham uranyum / uranyum cevheri → uranyum külçesi (1 XP)
• Ham plütonyum / plütonyum cevheri → plütonyum külçesi (2 XP)
• Ham kurşun / kurşun cevheri → kurşun külçesi (0.5 XP)
  Yüksek fırın 2 kat hızlıdır.

# Bloklar
• 9 külçe ↔ 1 blok (uranyum, plütonyum, kurşun)

# Kurşun zırh (demir zırh desenleri)
• Miğfer: 5 · Göğüslük: 8 · Tozluk: 7 · Çizme: 4 kurşun külçesi

# Geiger Sayacı
  · C ·
  B R B
  B D B
• C = cam panel, B = bakır külçesi, R = kızıltaş, D = demir külçesi

# RTG
  K D K
  B U B
  K R K
• K = kurşun, D = demir, B = bakır, U = uranyum külçesi, R = kızıltaş

# Prusya Mavisi (şekilsiz, 2 adet)
• Mavi boya + 2 demir parçacığı + cam şişe

# El Kitabı (şekilsiz)
• Kitap + kurşun külçesi""",

    # ---------------------------------------------------------------- komutlar
    "guide.isotopia.commands.title": "Komutlar",
    "guide.isotopia.commands.body": """Tüm komutlar operatör (OP, seviye 2) yetkisi ister.

# /isotopia rate
Bulunduğun yerdeki anlık doz hızını (zırh dahil) gösterir.

# /isotopia dose <oyuncular>
Seçilen oyuncuların birikmiş dozunu ve doz hızını gösterir.
  Örnek: /isotopia dose @a

# /isotopia dose <oyuncular> set <Sv>
Dozu ayarlar (0–100). Belirti testleri için.
  Örnek: /isotopia dose @s set 3.5

# /isotopia contamination
Bulunduğun chunk'ın kirlilik değerini gösterir.

# /isotopia contamination set <mSv/s>
Chunk'ı kirletir. O chunk'taki herkes bu ek doz hızını alır.
  Örnek: /isotopia contamination set 0.5

# /isotopia contamination clear
Chunk'ı temizler.""",

    # ---------------------------------------------------------------- ipuçları
    "guide.isotopia.tips.title": "İpuçları & SSS",
    "guide.isotopia.tips.body": """# Hızlı ipuçları
• Uranyum madenciliğinde envanterini sık sık boşalt. 2 stack ham uranyum, damar başında durmaktan daha tehlikelidir.
• Bir su havuzu ucuz bir kalkandır (%30/blok). 3 blok su ≈ %66 keser.
• Uranyum ve plütonyum cevherleri karanlıkta hafifçe parlar; gece görüşüyle değil, gözle de fark edilir.
• Plütonyumu elmas kazma olmadan kırarsan hiçbir şey düşmez.
• İpeksi dokunuşla cevheri alabilirsin ama cevher de envanterde radyasyon yayar.

# SSS
• §eGeiger sürekli tıklıyor, radyasyon var mı?§r
  Hayır. 0.35 tık/s arka plan sayımı normaldir. Gerçek sayaçlar da kozmik ışınları sayar.
• §eDozum neden düşmüyor?§r
  Doz hızın 20 µSv/s üstünde, onarım durdu. Envanterini kontrol et.
• §eKurşun zırh neden %100 korumuyor?§r
  Hiçbir zırh korumaz. Gerçek kurşun önlükler de gama ışınlarının ancak bir kısmını durdurur.
• §eRTG neden fırın boşken ya da ben uzaktayken yakıt yiyor?§r
  Radyoaktif bozunma durdurulamaz. Yakıtı korumak istiyorsan RTG'yi kır: item halindeyken süre sayılmaz.
• §eÖlünce dozum ne olur?§r
  Sıfırlanır. El kitabını tekrar almazsın; kaybettiysen tarifini kullan.""",
}

EN = {
    "guide.isotopia.title": "☢ Isotopia Handbook",
    "guide.isotopia.footer": "Wheel: scroll · Page ↑/↓: chapter · U/Esc: close",
    "key.isotopia.handbook": "Isotopia Handbook",
    "key.category.isotopia.main": "Isotopia",
    "item.isotopia.handbook": "Isotopia Handbook",
    "guide.isotopia.status.title": "Your Status",
    "guide.isotopia.status.h_now": "# Right now",
    "guide.isotopia.status.rate": "Dose rate: §e%s",
    "guide.isotopia.status.dose": "Accumulated dose: §e%s Sv",
    "guide.isotopia.status.armor": "Lead armor pieces: §e%s/4",
    "guide.isotopia.status.h_stage": "# Diagnosis",
    "guide.isotopia.status.h_forecast": "# Forecast",
    "guide.isotopia.status.next": "At this rate you reach §6%s Sv§r in §c%s§r.",
    "guide.isotopia.status.lethal": "Time left until the lethal dose (6 Sv): §c%s§r.",
    "guide.isotopia.status.recover": "Your body is repairing: fully clean in §a%s§r.",
    "guide.isotopia.status.clean": "§aYou are clean.§r No accumulated dose.",
    "guide.isotopia.status.h_advice": "# What should you do?",
    "guide.isotopia.time.s": "%ss",
    "guide.isotopia.time.m": "%sm %ss",
    "guide.isotopia.time.h": "%sh %sm",
    "guide.isotopia.stage.0": "§aHealthy.§r No symptoms below 0.5 Sv.",
    "guide.isotopia.stage.1": "§e0.5 Sv+ — Mild exposure.§r Occasional nausea.",
    "guide.isotopia.stage.2": "§e1 Sv+ — Mild radiation sickness.§r Weakness and hunger.",
    "guide.isotopia.stage.3": "§62 Sv+ — Radiation sickness.§r Max health −2 hearts.",
    "guide.isotopia.stage.4": "§63 Sv+ — Severe radiation sickness.§r −4 hearts, Slowness, Weakness II.",
    "guide.isotopia.stage.5": "§c4.5 Sv+ — Tissue damage.§r −6 hearts and periodic Wither.",
    "guide.isotopia.stage.6": "§4§l6 Sv+ — LETHAL DOSE.§r Taking damage every second. Use Prussian Blue now!",
    "guide.isotopia.advice.safe": "• Environment is safe. Below the repair threshold (20 µSv/s) your body slowly clears dose.",
    "guide.isotopia.advice.elevated": "• Elevated dose rate. Repair has §cstopped§r. Find the source (Geiger) and add distance or blocks.",
    "guide.isotopia.advice.high": "• §6High radiation.§r Too close to a source or carrying too much uranium. Move away or shield.",
    "guide.isotopia.advice.danger": "• §c§lDANGER.§r You will be sick within minutes. Leave now!",
    "guide.isotopia.advice.medicine": "• High dose: drink §9Prussian Blue§r (−0.75 Sv, 60 s cooldown), then rest somewhere clean.",
    "guide.isotopia.advice.armor": "• A full lead armor set blocks 85% of radiation. Complete your set.",
    "guide.isotopia.roadmap.title": "Roadmap",
    "guide.isotopia.roadmap.body": """Isotopia adds an invisible hazard: §eionizing radiation§r. You can't see or hear it; you can only measure it.

# 1. Find lead
• Lead ore: Y §e−40 to 64§r, as common as iron. Stone pickaxe. Smelt raw lead into ingots.
# 2. Build a Geiger counter
• Glass pane on top; copper–redstone–copper; copper–iron–copper. Hold it to see the dose panel and hear clicks.
# 3. Wear lead armor
• Iron armor patterns with lead ingots. A full set blocks §a85%§r of radiation.
# 4. Find uranium
• Below Y §e24§r, densest around −20. Iron pickaxe. Follow the clicks.
# 5. Stock Prussian Blue
• Blue dye + 2 iron nuggets + glass bottle → 2. Removes 0.75 Sv.
# 6. Process and store uranium
• Carried uranium irradiates you (64 ingots ≈ 3.2 mSv/s). Store it far away, surrounded by lead blocks.
# 7. Build an RTG
• Fuel it with uranium; adjacent furnaces burn without fuel.
# 8. Plutonium
• Deepest deepslate (Y −64 to −24), very rare, diamond pickaxe. Burns 3× longer in an RTG.""",
    "guide.isotopia.ores.title": "Ores",
    "guide.isotopia.ores.body": """# Uranium Ore
• Bottom of the world to Y §e24§r (trapezoid, peak ≈ −20). 4 attempts/chunk, vein size 5, 50% discarded when exposed to air.
• Iron pickaxe. Drops 1 raw uranium (Fortune), 1-3 XP. Light level 3. 0.35 mSv/s at 1 m.
# Plutonium Ore (deepslate only)
• Y §e−64 to −24§r. 2 attempts/chunk, vein size 3. Rarer than diamonds.
• Diamond pickaxe. Drops 1 raw plutonium, 3-7 XP. Light level 5. 0.9 mSv/s at 1 m.
# Lead Ore
• Y §e−40 to 64§r. 8 attempts/chunk, vein size 9. Stone pickaxe. Drops 1-2 raw lead.
# Prospecting
• Strip-mine around Y −20 with a Geiger counter in hand. Stone attenuates; if the rate jumps after mining one block, the vein is right behind it.""",
    "guide.isotopia.plutonium.title": "Plutonium",
    "guide.isotopia.plutonium.body": """Real plutonium is almost entirely man-made (neutron capture in U-238). In Isotopia it forms as a rare deep ore.

# Why it matters
• §6RTG fuel:§r 1 ingot = §e3 days§r of heat (uranium: 1 day). Real RTGs (Voyager, Curiosity) use Pu-238.
# Radiation
• Ore 0.9 · raw 0.08/item · ingot 0.12/item · block 12 placed / 1.1 carried (mSv/s)
# Handling
• 16 ingots = 1.9 mSv/s; with full lead armor 0.29 mSv/s. Put it in an RTG as soon as possible.""",
    "guide.isotopia.physics.title": "Radiation Physics",
    "guide.isotopia.physics.body": """# Units
• §eSievert (Sv)§r: biologically effective dose. §eDose rate§r: mSv per second. Time is compressed for gameplay.
# Inverse-square law
• Uranium block (5 mSv/s at 1 m): 2 m → 1.25, 4 m → 0.31, 8 m → 0.08. Sources beyond 8 blocks are ignored.
# Shielding
Every block on the straight line from source to you attenuates multiplicatively:
• Lead block ×0.04 · heavy blocks (obsidian, metal blocks, reinforced deepslate) ×0.2 · other opaque blocks ×0.55 · water ×0.7 · air/glass ×1
# Carried items
• Uranium ore 0.02 · raw 0.03 · ingot 0.05 · block 0.45; plutonium ore 0.05 · raw 0.08 · ingot 0.12 · block 1.1; fueled RTG 0.15 (per item)
# Contamination
• Contaminated chunks add their rate to everyone inside; blocks don't help, only armor and leaving.
# Total
Rate = (blocks + inventory + contamination) × armor transmission, computed once per second.""",
    "guide.isotopia.dose.title": "Dose & Symptoms",
    "guide.isotopia.dose.body": """# Thresholds (accumulated dose)
• §e0.5 Sv§r nausea · §e1 Sv§r Weakness + Hunger · §62 Sv§r −2 hearts · §63 Sv§r −4 hearts, Slowness · §c4.5 Sv§r −6 hearts, Wither · §4§l6 Sv§r lethal (1 heart/s, bypasses armor)
# Recovery
• Below §a20 µSv/s§r your body repairs §a0.2 mSv/s§r: 1 Sv ≈ 83 minutes. Repair stops in radiation.
# Death
• Dose resets on death. Creative/spectator players don't accumulate dose.""",
    "guide.isotopia.geiger.title": "Geiger Counter",
    "guide.isotopia.geiger.body": """Works in either hand.
# Sound
• Random (Poisson) clicks: 0.35/s background + 55/s per mSv/s. At very high rates clicks merge into a hiss: leave.
# Panel
• Line 1: dose rate, colored §agreen§r < 20 µSv/s · §eyellow§r < 0.3 · §6orange§r < 2 · §cred§r. Line 2: accumulated dose. Bar: 0 → 6 Sv with threshold notches.
# Triangulation
• Walk 3-4 blocks; if clicks increase you're heading the right way. Double rate ≈ 30% closer.""",
    "guide.isotopia.protection.title": "Protection",
    "guide.isotopia.protection.body": """Three rules: §eTIME, DISTANCE, SHIELDING.§r
# Lead armor
• Helmet 15% · Chestplate 35% · Leggings 25% · Boots 10% → §afull set 85%§r. Armor 2/5/4/1 (total 12; iron is 15): lead is soft but heavy (knockback resistance 0.1). Repaired with lead ingots.
# Safe storage
• Surround the chest with lead blocks on all six sides; feed it with hoppers from a distance. Your Geiger should read green next to it.""",
    "guide.isotopia.medicine.title": "Prussian Blue",
    "guide.isotopia.medicine.body": """A real antidote for radioactive cesium/thallium poisoning.
# Use
• Right-click: −§a0.75 Sv§r instantly, 60 s cooldown, stacks to 16.
# Recipe (shapeless, makes 2)
• Blue dye + 2 iron nuggets + glass bottle
# Strategy
• Leave the radiation first; otherwise the dose just builds up again.""",
    "guide.isotopia.rtg.title": "RTG",
    "guide.isotopia.rtg.body": """# Recipe
  L I L / C U C / L R L — L lead ingot, I iron ingot, C copper ingot, U uranium ingot, R redstone
# Fuel
• Right-click with an ingot: uranium §e1 day§r, plutonium §63 days§r. Capacity 8 days. Empty hand: status.
# Behavior
• Every adjacent furnace (any of 6 sides) burns without fuel. §cDecay never stops§r: not when furnaces are idle, not while you are away and the chunk is unloaded. Only a broken RTG in item form keeps its fuel.
• Comparator output 0–15 = fuel level. Light level 9 while active.
# Breaking
• Fuel stays in the item (shown in tooltip). A fueled RTG item emits 0.15 mSv/s.
# Radiation
• 1.2 mSv/s at 1 m while active.""",
    "guide.isotopia.recipes.title": "Recipes",
    "guide.isotopia.recipes.body": """# Smelting / blasting
• Raw/ore → ingot for uranium, plutonium and lead.
# Blocks
• 9 ingots ↔ 1 block
# Lead armor
• Iron armor patterns with lead ingots
# Geiger Counter
  · G · / C R C / C I C — G glass pane, C copper ingot, R redstone, I iron ingot
# RTG
  L I L / C U C / L R L
# Prussian Blue (shapeless ×2)
• Blue dye + 2 iron nuggets + glass bottle
# Handbook (shapeless)
• Book + lead ingot""",
    "guide.isotopia.commands.title": "Commands",
    "guide.isotopia.commands.body": """All require operator level 2.
# /isotopia rate
Dose rate at your position.
# /isotopia dose <players> [set <Sv>]
Query or set accumulated dose.
# /isotopia contamination [set <mSv/s> | clear]
Query, set or clear the current chunk's contamination.""",
    "guide.isotopia.tips.title": "Tips & FAQ",
    "guide.isotopia.tips.body": """• Empty your inventory often while mining uranium.
• Water is a cheap shield (30% per block).
• Plutonium ore drops nothing without a diamond pickaxe.
# FAQ
• §eThe Geiger clicks constantly?§r 0.35/s background is normal (cosmic rays).
• §eMy dose isn't dropping?§r Your rate is above 20 µSv/s, so repair has stopped. Check your inventory.
• §eWhy does the RTG burn fuel with idle furnaces?§r Radioactive decay can't be stopped.""",
}
