# 🌿 MiPlano — Gestion de Planning

Application mobile de gestion de planning développée en **Kotlin Multiplatform** (Android + iOS).

## ✨ Design — Direction "Soft & Moderne"

| Élément       | Valeur                                     |
|---------------|--------------------------------------------|
| Typographie   | DM Sans                                    |
| Couleur 1     | Indigo `#6366F1`                           |
| Couleur 2     | Violet `#8B5CF6`                           |
| Couleur 3     | Bleu `#3B82F6`                             |
| Couleur 4     | Vert `#10B981`                             |
| Fond          | Lavande `#F8F7FC`                          |
| Coins         | Border-radius 14-16px, ombres douces       |

## 📱 Écrans

- **Accueil** — Statistiques, calendrier horizontal (strip), tâches du jour
- **Calendrier** — Vue mensuelle avec indicateurs, tâches par date
- **Nouvelle tâche** — Formulaire avec titre, description, date, horaire, priorité

## 🛠️ Architecture technique

| Couche       | Technologie                    |
|--------------|--------------------------------|
| UI           | Compose Multiplatform (M3)     |
| Navigation   | Jetpack Navigation Compose     |
| BD locale    | SQLDelight                     |
| DI           | Koin 4                         |
| Dates        | kotlinx-datetime               |
| Architecture | MVVM (ViewModel + StateFlow)   |

## 🚀 Lancer le projet

### Prérequis
- JDK 17+
- Android Studio Ladybug+ (ou Kotlin Multiplatform plugin)
- Xcode 15+ (pour iOS)

### Android
```bash
./gradlew :composeApp:installDebug
```

### iOS
1. Ouvrir `iosApp/iosApp.xcodeproj` dans Xcode
2. Sélectionner un simulateur
3. Run (⌘R)

## 📂 Structure du projet

```
miplano/
├── composeApp/                 # Module partagé + plateformes
│   └── src/
│       ├── commonMain/         # Code commun (UI, data, navigation)
│       ├── androidMain/        # Implémentation Android
│       └── iosMain/            # Implémentation iOS
├── iosApp/                     # App iOS (Swift wrapper)
├── build.gradle.kts            # Build racine
└── settings.gradle.kts
```

## 📋 Roadmap

- [ ] Picker de date natif dans le formulaire
- [ ] Picker d'heure natif
- [ ] Gestion des catégories (couleurs, icônes)
- [ ] Notifications / rappels
- [ ] Mode sombre
- [ ] Export / import de données
- [ ] Backend (synchronisation cloud)
- [ ] Authentification
