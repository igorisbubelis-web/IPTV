# SMART IPTV Player – V1.0 (pradinis Android projektas)

Lietuviška IPTV programėlė, pirmiausia skirta Android TV, Google TV ir TV Box. Veikia tik su vartotojo pateiktais teisėtais TV srautais. Kanalai ir prenumerata nepridedami.

## Įdiegimo būsena

Tai programos šaltinio projektas, **ne APK**. Aplinkoje nebuvo Android SDK, Gradle ir prieigos prie jų atsisiuntimo serverių. Android kompiliavimas ir TV pultelio / tikrų srautų bandymai neatlikti. M3U analizatoriaus testas atliktas (TEST-RESULT.txt).

## Kaip sukompiliuoti APK

1. Kompiuteryje įdiekite oficialų Android Studio (https://developer.android.com/studio), JDK 17 ir Android SDK 35. Išskleiskite ZIP archyvą.
2. Android Studio atidarykite išskleistą `smart-iptv-player` aplanką, ne atskirą Java failą. Sinchronizuokite Gradle (AGP 8.7.3, Gradle 8.9; jei reikia, pasirinkite vietinę Gradle 8.9 distribuciją arba sukurkite wrapper komandą `gradle wrapper --gradle-version 8.9`). Internetas reikalingas bibliotekoms. Gradle wrapper JAR šiame archyve nėra.
3. Vykdykite `gradle :app:assembleDebug` arba Android Studio Build → Build APK(s). APK bus `app/build/outputs/apk/debug/app-debug.apk`.
4. APK perkelkite į TV Box ir įdiekite suteikę leidimą diegti iš patikimos pasirinktos failų tvarkyklės, arba naudokite `adb install -r app/build/outputs/apk/debug/app-debug.apk`. Po įdiegimo atšaukite nereikalingus diegimo leidimus.

Alternatyva: įkelkite projektą į savo GitHub saugyklą ir rankiniu būdu paleiskite pridėtą `Android debug APK` Actions workflow. Atsisiųskite jo artefaktą. Sąskaitos, išlaidos ar publikavimas šiame etape neinicijuoti; patikrinkite GitHub kvotas prieš paleidimą. Numatytas Android 8.0+ (API 26), TV launcher manifestas.

## Pirmas paleidimas (administratorius)

1. Sukurkite ir pakartokite savo 4–8 skaitmenų PIN. Gamyklinio PIN nėra.
2. Pasirinkite M3U URL, M3U failą arba Xtream Codes (serveris, vardas, slaptažodis; naudojamas get.php M3U sąrašas, ne pilna Xtream API).
3. Palaukite, kol atsiras kanalai. Pasirinkite 10 arba 12 kortelių eilėje per užrakintus nustatymus.
4. Spauskite užraktą kiekvieną kartą norėdami keisti techninius parametrus. Po kiekvieno administratoriaus veiksmo meniu uždaromas, kitas veiksmas vėl reikalauja PIN. Po penkių nesėkmingų bandymų laikinai blokuojamas įvedimas.

## Kasdienis naudojimas

- Rodyklės: kanalų pasirinkimas; OK: žiūrėti; ilgai OK: mėgstami.
- Žiūrint: OK arba Atgal grąžina į kanalus; aukštyn / žemyn perjungia transliaciją.
- Viršuje: kategorijos, paieška, tinklelio / sąrašo perjungimas. TV tinklelis 10 arba 12, telefone – 3 stulpeliai, plačiame ekrane – TV tinklelis.
- Išsaugomas paskutinis kanalas, rodinio tipas, mėgstamiausi ir grojaraštis. Paleidus programėlę vėl, bandoma tęsti paskutinį kanalą.
- Nuotolinis sąrašas atnaujinamas paleidimo metu, jei ankstesnė kopija senesnė nei para. Nesėkmingas atnaujinimas ankstesnės kopijos nepakeičia. Srautui nutrūkus bandoma atkurti ryšį.

## Saugumas ir ribos

PIN tikrinamas naudojant atsitiktinę druską ir PBKDF2; grojaraštis bei tiekėjo URL laikomi šifruotame vidiniame faile su Android Keystore AES-GCM raktu. Vietinis išsaugojimas neapsaugo nuo Android sistemoje atlikto programėlės duomenų išvalymo, pašalinimo, root prieigos ar gamyklinio atkūrimo. Atskiras eksportas / atsarginės kopijos atkūrimas po pašalinimo neįdiegtas. Pamiršus PIN nėra apeinamo numatyto kodo; ištrynus programos duomenis reikės viską nustatyti iš naujo. Jei reikia uždrausti pašalinimą, tikrinkite konkretaus TV įrenginio apribojimus.

HTTP palaikomas senesniems IPTV tiekėjams, tačiau nešifruotas HTTP gali atskleisti prisijungimo duomenis tinkle – rinkitės HTTPS, kai įmanoma. Nėra reklamų, analitikos, programėlės prenumeratos ar integruotų mokėjimų.

EPG rodinys, filmų / serialų biblioteka, keli grojaraščiai vienu metu, automatinis paleidimas po įrenginio įjungimo, kitos kalbos ir išorinės atsarginės kopijos nėra V1.0 funkcijos. Grojaraščio parseris atpažįsta EPG metaduomenis, bet programų gidas nerodomas. Media3 priklausomybės numato HLS, DASH ir įprastus progresyvius srautus (įskaitant MPEG-TS); konkretus formatų, kodekų ir tiekėjo suderinamumas turi būti patikrintas realiame įrenginyje. DRM, specialūs tiekėjo HTTP antraščių reikalavimai, UDP ir RTSP nenumatyti.

## Prieš naudojimą patikrinti televizoriuje

- Android TV launcher ir programėlės atidarymas; pultelio fokusas, 10 ir 12 kortelių išdėstymas, sąrašo perjungimas.
- PIN sukūrimas, neteisingi bandymai, nustatymų užrakinimas, keitimas; perjungimas į kitas programėles ir grįžimas.
- Realus teisėtas M3U / Xtream tiekėjas; failo importas; logotipai; paieška, kategorijos, mėgstami.
- HLS ir MPEG-TS atkūrimas, garsas, perjungimas, nutrūkusio interneto atkūrimas, ankstesnio sąrašo išsaugojimas po nepavykusio atnaujinimo.
- Paleidimas iš naujo, paskutinio kanalo atkūrimas ir konfigūracijos išsaugojimas.
