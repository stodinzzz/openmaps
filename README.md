# OpenMaps

Application Android de cartographie et de navigation open source, sans Google: tuiles vectorielles OpenFreeMap via MapLibre, recherche Photon (Komoot), routage Valhalla self hosted, design Material 3 Expressive, compatible Android Auto (Car App Library).

## Modules

* `app`: point d'entree, ecrans accueil, carte, itineraires
* `designsystem`: theme Material 3 Expressive (MaterialExpressiveTheme, MotionScheme.expressive)
* `core-map`: styles de carte OpenFreeMap (dark, light, navigation)
* `core-search`: recherche d'adresses et de lieux via Photon
* `core-routing`: calcul d'itineraires via Valhalla
* `car`: session Android Auto (NavigationTemplate, gabarit autoroute)

## Stack

Kotlin 2.5.0, AGP 9.5.3, Compose BOM 2026.12.00, Material3 1.5.0, MapLibre Compose 0.20.0, Car App Library 1.7.0. compileSdk 37, minSdk 26, targetSdk 37.

## Services requis (self hosted)

* Photon: `https://photon.komoot.io/api/?q=...` (ou instance perso)
* Valhalla: instance perso recommandee, ex `https://valhalla.example.com/route`

## APK de test avec Obtainium

A chaque push sur `main`, GitHub Actions construit une APK debug et la publie dans une release GitHub (tag `nightly-<numero de run>`, asset `openmaps.apk`). Voir le workflow dans `.github/workflows/build-apk.yml`.

Sur le telephone:

1. Installer Obtainium depuis ses releases officielles: https://github.com/ImranR98/Obtainium/releases (prendre le dernier APK, universal ou arm64 v8a)
2. Dans Obtainium, ajouter une app avec l'URL du repo: `https://github.com/stodinzzz/openmaps`
3. Obtainium detecte la derniere release `nightly-*`, telecharge `openmaps.apk` et l'installe. Les mises a jour sont proposees automatiquement a chaque nouveau build.

Les APK sont signees avec la meme cle de debug (mise en cache dans le CI), donc les mises a jour s'installent par dessus l'app existante. Si la cle venait a changer, il faudrait desinstaller puis reinstaller une fois.
