# OpenMaps

Application Android de cartographie et de navigation open source, sans Google: tuiles vectorielles OpenFreeMap via MapLibre, recherche Photon (Komoot), routage Valhalla self hosted, design Material 3 Expressive, compatible Android Auto (Car App Library).

## Modules

- `app`: point d'entree, ecrans accueil, carte, itineraires
- `designsystem`: theme Material 3 Expressive (MaterialExpressiveTheme, MotionScheme.expressive)
- `core-map`: styles de carte OpenFreeMap (dark, light, navigation)
- `core-search`: recherche d'adresses et de lieux via Photon
- `core-routing`: calcul d'itineraires via Valhalla
- `car`: session Android Auto (NavigationTemplate, gabarit autoroute)

## Stack

Kotlin 2.5.0, AGP 9.5.3, Compose BOM 2026.12.00, Material3 1.5.0, MapLibre Compose 0.20.0, Car App Library 1.7.0. compileSdk 37, minSdk 26, targetSdk 37.

## Services requis (self hosted)

- Photon: `https://photon.komoot.io/api/?q=...` (ou instance perso)
- Valhalla: instance perso recommandee, ex `https://valhalla.example.com/route`
