<div align="center">

# 🗺️ OpenMaps

**Cartographie et navigation Android open source, sans Google.**

[![APK nightly](https://github.com/stodinzzz/openmaps/actions/workflows/apk.yml/badge.svg)](https://github.com/stodinzzz/openmaps/actions/workflows/apk.yml)
[![Licence MIT](https://img.shields.io/badge/licence-MIT-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?logo=android)](https://developer.android.com)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-2026.12.00-4285F4.svg?logo=jetpackcompose)](https://developer.android.com/compose)

</div>

OpenMaps est une application Android de cartographie et de navigation 100 % open source, pensée comme une alternative privée à Google Maps: tuiles vectorielles, recherche d'adresses, calcul d'itinéraires et interface Material 3 Expressive, le tout compatible Android Auto.

## 📸 Aperçu

| Accueil | Fiche lieu | Itinéraires | Navigation tour à tour |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.jpg" width="200" alt="Accueil"> | <img src="docs/screenshots/place.jpg" width="200" alt="Fiche lieu"> | <img src="docs/screenshots/routes.jpg" width="200" alt="Itinéraires"> | <img src="docs/screenshots/navigation.jpg" width="200" alt="Navigation"> |

## Sommaire

* [Fonctionnalités](#fonctionnalités)
* [Stack technique](#stack-technique)
* [Architecture](#architecture)
* [APK de test avec Obtainium](#apk-de-test-avec-obtainium)
* [Compiler en local](#compiler-en-local)
* [Services requis](#services-requis)
* [Android Auto](#android-auto)
* [Feuille de route](#feuille-de-route)
* [Licence](#licence)

## Fonctionnalités

* Carte vectorielle temps réel avec les styles OpenFreeMap (dark, liberty, bright) via MapLibre Native
* Recherche d'adresses et de points d'intérêt (Photon)
* Calcul d'itinéraires voiture, vélo, piéton (Valhalla)
* Interface Material 3 Expressive, thème sombre, animations
* Navigation tour à tour
* Compatible Android Auto (Car App Library, NavigationTemplate)

## Stack technique

| Couche | Technologie | Version |
| --- | --- | --- |
| Langage | Kotlin | 2.5.0 |
| Build | AGP / Gradle | 9.5.3 / 9.6.0 |
| UI | Jetpack Compose + Material 3 | BOM 2026.12.00, material3 1.5.0 |
| Carte | MapLibre Compose (runtime Vulkan) | 0.20.0 |
| Android Auto | Car App Library | 1.7.0 |
| SDK | compileSdk / minSdk / targetSdk | 37 / 26 / 37 (Android 17) |

Ressources: [MapLibre Compose](https://maplibre.org/maplibre-compose/), [OpenFreeMap](https://openfreemap.org), [Material 3 Expressive](https://m3.material.io), [Car App Library](https://developer.android.com/training/cars/apps), [Android Studio](https://developer.android.com/studio)

## Architecture

* `app` : point d'entrée, écrans accueil, carte, itinéraires
* `designsystem` : thème Material 3 Expressive (MaterialExpressiveTheme, MotionScheme.expressive)
* `core-map` : styles de carte OpenFreeMap (dark, liberty, bright)
* `core-search` : recherche d'adresses via Photon
* `core-routing` : calcul d'itinéraires via Valhalla
* `car` : session Android Auto (NavigationTemplate)

## APK de test avec Obtainium

À chaque push sur `main`, GitHub Actions compile une APK debug et la publie dans la release `nightly` du repo (asset `openmaps-debug.apk`), téléchargeable directement ici: [Releases](https://github.com/stodinzzz/openmaps/releases). Voir le workflow: [.github/workflows/apk.yml](.github/workflows/apk.yml).

Sur le téléphone:

1. Installer Obtainium depuis ses releases officielles: [github.com/ImranR98/Obtainium/releases](https://github.com/ImranR98/Obtainium/releases)
2. Dans Obtainium, ajouter une app avec l'URL du repo: `https://github.com/stodinzzz/openmaps` (doc des sources: [wiki.obtainium.imranr.dev/sources](https://wiki.obtainium.imranr.dev/sources/))
3. Obtainium détecte la release `nightly`, télécharge `openmaps-debug.apk` et l'installe. Les mises à jour sont proposées automatiquement à chaque nouveau build.

Les APK sont signées avec la même clé de debug (mise en cache dans le CI), donc les mises à jour s'installent par dessus l'application existante.

## Compiler en local

Prérequis: JDK 21 et Android Studio, ou Gradle 9.6.0.

```bash
git clone https://github.com/stodinzzz/openmaps.git
cd openmaps
gradle wrapper --gradle-version 9.6.0
./gradlew :app:assembleDebug
```

L'APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`. Avec Android Studio: ouvrir le dossier du projet, puis menu Build, puis Build APK(s).

## Services requis

* Recherche: instance Photon publique `https://photon.komoot.io/api/`, ou self hosted: [komoot/Photon](https://github.com/komoot/Photon)
* Routage: instance Valhalla self hosted recommandée: [valhalla.github.io/valhalla](https://valhalla.github.io/valhalla/)

## Android Auto

Le module `car` expose un service Car App Service (catégorie NAVIGATION) avec NavigationTemplate. Pour tester sur PC: l'application Desktop Head Unit, doc officielle: [developer.android.com/training/cars/testing](https://developer.android.com/training/cars/testing).

## Feuille de route

* [ ] Recherche Photon branchée dans l'écran d'accueil
* [ ] Itinéraire Valhalla affiché sur la carte (polyline + étapes)
* [ ] Écran de navigation tour à tour
* [ ] Carte MapLibre dans le NavigationTemplate Android Auto
* [ ] Tuiles hors ligne
* [ ] Publication Google Play (catégorie navigation)

## Licence

MIT, voir [LICENSE](LICENSE).
