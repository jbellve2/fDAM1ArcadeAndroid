# fdam1Race — Car Runner 🚗💨

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![minSdk](https://img.shields.io/badge/minSdk-31%20(Android%2012)-brightgreen)](https://developer.android.com/about/versions/12)
[![Gradle](https://img.shields.io/badge/Gradle-9.2.1-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![AGP](https://img.shields.io/badge/Android%20Gradle%20Plugin-9.0.1-3DDC84?logo=gradle&logoColor=white)](https://developer.android.com/build/releases/gradle-plugin)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![GitHub last commit](https://img.shields.io/github/last-commit/jbellve2/fDAM1ArcadeAndroid)](https://github.com/jbellve2/fDAM1ArcadeAndroid/commits/master)
[![GitHub repo size](https://img.shields.io/github/repo-size/jbellve2/fDAM1ArcadeAndroid)](https://github.com/jbellve2/fDAM1ArcadeAndroid)
[![GitHub stars](https://img.shields.io/github/stars/jbellve2/fDAM1ArcadeAndroid)](https://github.com/jbellve2/fDAM1ArcadeAndroid/stargazers)

> **fdam1Race** (que es mostra com a **Car Runner**) és un joc arcade de cotxes per a Android fet amb Kotlin i Jetpack Compose. Condueix el teu cotxe per una carretera de tres carrils, esquiva el trànsit, recull garrafes de combustible i aguanta el màxim de temps possible mentre la velocitat no deixa de pujar.

Tota la interfície i els textos del joc són en català.

---

## 📸 Captures de pantalla

### Menú principal
Títol del joc, instruccions ràpides, rècord guardat i botó per començar la partida.

![Menú principal](images/01-menu.png)

### Partida en joc
HUD amb punts, velocitat i combustible, carretera de tres carrils amb trànsit, garrafes de combustible i botó de pausa.

![Partida en joc](images/02.joc.png)

---

## ✨ Característiques

- **Carretera de tres carrils** amb trànsit generat proceduralment: cotxes de diferents tipus i colors (sedans, compactes i furgonetes).
- **Control tàctil senzill**: arrossega el dit horitzontalment per moure el cotxe entre els carrils, amb inclinació del vehicle segons la velocitat lateral.
- **Combustible**: el dipòsit es va buidant amb el temps (més de pressa com més ràpid vas). Les garrafes grogues et donen **+24% de combustible** i **+50 punts**.
- **Velocitat progressiva**: la partida comença a 80 km/h i augmenta gradualment fins a un màxim, fent que cada vegada costi més esquivar el trànsit.
- **Puntuació i rècord**: sumes punts per la distància recorreguda i per cada garrafa recollida; el rècord es guarda al dispositiu.
- **Pausa completa**: botó de pausa, botó enrere d'Android i pausa automàtica quan l'aplicació passa a segon pla.
- **Dos motius de derrota**: xocar contra un altre vehicle o quedar-te sense combustible, amb partícules, sacsejada de pantalla i fum del motor.
- **Interfície immersiva** en vertical, amb pantalla sempre encesa durant la partida.
- **Gràfics 100% procedurals**: tot el dibuix es fa amb el Canvas de Compose, sense imatges externes al joc.

---

## 🎮 Com es juga

1. **Arrossega el dit** horitzontalment per moure el cotxe entre els tres carrils.
2. **Esquiva els cotxes** que baixen pel trànsit.
3. **Recull les garrafes grogues** per recarregar combustible i sumar punts.
4. **Aguanta el màxim de temps possible**: la velocitat va augmentant i el combustible es va consumint.

Consell: mira sempre la part de dalt de la carretera per anticipar-te als cotxes que venen.

### Controls

| Acció | Com es fa |
| --- | --- |
| Mover el cotxe | Arrossegar el dit horitzontalment sobre la carretera |
| Pausar la partida | Botó de pausa o botó enrere d'Android |
| Continuar la partida | Botó `CONTINUA` de la pantalla de pausa |
| Reiniciar o tornar al menú | Botons `REINICIA` / `TORNA AL MENÚ` o botó enrere |
| Començar una partida | Botó `COMENÇA` del menú principal |
| Tornar-ho a provar | Botons `TORNA-HO A PROVAR` / `MENÚ` de la pantalla de game over |

### Regles

| Element | Efecte |
| --- | --- |
| Garrafa de combustible | +24% de combustible (fins a un màxim del 100%) i +50 punts |
| Trànsit | Si xoques contra un cotxe, la partida s'acaba |
| Consum de combustible | El dipòsit baixa gradualment; si arriba a 0%, la partida s'acaba |
| Distància recorreguda | Puntua en funció de la velocitat de la carretera |
| Rècord | Es desa automàticament al dispositiu quan superes la teva millor puntuació |

---

## 🏗️ Arquitectura del projecte

El projecte separa la lògica del joc de la interfície:

- **`game/`** — motor pur en Kotlin, independent d'Android i comprovable amb tests unitaris:
  - `GameEngine.kt`: estat de la partida, velocitat, combustible, col·lisions, generació de trànsit i garrafes, partícules i puntuació. També conté `GameConfig` amb totes les constants de configuració.
  - `GameModels.kt`: models i enums del joc (`GameStatus`, `GameOverReason`, `CarType`, `EnemyCar`, `FuelCan`, `Particle`).
- **`ui/`** — interfície amb Jetpack Compose:
  - `GameScreen.kt`: bucle de joc sincronitzat amb la pantalla, gest de moviment, pausa automàtica en segon pla i persistència del rècord.
  - `GameRenderer.kt`: dibuix de la carretera, el trànsit, el cotxe del jugador, les garrafes i les partícules.
  - `GameHud.kt`: HUD amb punts, velocitat, barra de combustible i botó de pausa.
  - `GameOverlays.kt`: pantalles de menú principal, pausa i game over.
  - `GameComponents.kt`: components reutilitzables de la interfície.
  - `ArtCars.kt` i `ArtScenery.kt`: dibuix procedural dels vehicles i del decorat (arbres, tanques, vegetació...).
  - `theme/`: tema i paleta de colors de l'aplicació.

```
app/src/main/java/vicent/bellver/fdam1race/
├── MainActivity.kt
├── game/
│   ├── GameEngine.kt
│   └── GameModels.kt
└── ui/
    ├── ArtCars.kt
    ├── ArtScenery.kt
    ├── GameComponents.kt
    ├── GameHud.kt
    ├── GameOverlays.kt
    ├── GameRenderer.kt
    ├── GameScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

### Detalls tècnics

- **Llenguatge**: Kotlin 2.0.21
- **Interfície**: Jetpack Compose (BOM 2024.09.00) + Material 3
- **Compilació**: Android Gradle Plugin 9.0.1, Gradle 9.2.1, `compileSdk` 36.1, `targetSdk` 36
- **Dispositiu mínim**: Android 12 (API 31)
- **Orientació**: vertical forçada (`portrait`) i mode immersiu
- **Món lògic**: 300 unitats d'amplada (3 carrils de 100 unitats); l'alçada s'adapta a la proporció de la pantalla
- **Sense dependències externes de joc**: tot el dibuix es fa amb el Canvas de Compose
- **Paquet de l'aplicació**: `vicent.bellver.fdam1race`

---

## 🚀 Compilar i executar

### Requisits

- Android Studio amb suport per a AGP 9.0.1 (o JDK 17+ i Android SDK amb API 36)
- Gradle 9.2.1 (el projecte no inclou els scripts `gradlew`)
- Un emulador o dispositiu Android 12 o superior

### Des de la línia d'ordres

```powershell
# Compila l'APK de depuració
gradle assembleDebug

# Executa els tests unitaris del motor
gradle testDebugUnitTest

# Instal·la'l en un emulador o dispositiu connectat
gradle installDebug
```

L'APK es genera a `app/build/outputs/apk/debug/app-debug.apk`.

També pots obrir el projecte directament amb Android Studio i prémer **Run**.

---

## 🧪 Tests

Els tests unitaris de `app/src/test/java/vicent/bellver/fdam1race/game/GameEngineTest.kt` comproven 17 casos del motor del joc, entre els quals:

- Que l'estat inicial de la partida és correcte i que la velocitat augmenta gradualment fins al màxim.
- Que el combustible es consumeix i que la partida s'acaba quan arriba a zero.
- Que recollir una garrafa recarrega el dipòsit, suma punts i genera espurnes, sense superar mai la capacitat màxima.
- Que el combustible cau més lentament que els cotxes del trànsit.
- Que la generació automàtica produeix cotxes i garrafes, amb un màxim de dues garrafes a la pantalla.
- Que les onades de cotxes no bloquegen mai dos cops seguits el mateix carril a la part superior.
- Que xocar contra un cotxe acaba la partida immediatament, però que un cotxe en un altre carril no provoca cap xoc.
- Que el jugador es pot moure horitzontalment, que queda limitat dins de la carretera i que el cotxe s'inclina en moure's de costat.
- Que la pausa congela la partida i que reprendre-la la continua.
- Que el menú fa desfilar el decorat i que començar una partida reinicia l'estat.
- Que l'alçada del món manté el jugador ancorat a la part inferior de la pantalla.

```powershell
gradle testDebugUnitTest
```

---

## 🗺️ Idees per a futures versions

- Efectes de so i música.
- Més tipus de vehicle i obstacles (per exemple, camions o obres).
- Diferents escenaris o condicions meteorològiques.
- Rànquing en línia per competir amb altres jugadors.

---

## 📄 Llicència

Aquest projecte es publica sota la llicència [MIT](LICENSE).

Copyright © 2026 Vicent Bellver
