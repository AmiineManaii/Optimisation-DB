# OptBD - Démonstration d'Optimisation de Base de Données Mobile

## 📱 Description

Cette application Android démontre l'impact de l'optimisation des bases de données mobiles sur les performances d'une application. Elle compare deux modes de fonctionnement :

### 🔴 Mode NON OPTIMISÉ
- ❌ Requêtes sans index
- ❌ Chargement complet des données en mémoire
- ❌ Absence de pagination
- ❌ Accès fréquent à la base de données
- ❌ Pas de mise en cache

### ✅ Mode OPTIMISÉ
- ✓ Utilisation d'index sur les colonnes fréquemment recherchées
- ✓ Pagination des données (20 éléments par page)
- ✓ Requêtes ciblées et filtrées
- ✓ Mise en cache locale des résultats
- ✓ Chargement progressif des données

## 🎯 Objectifs

L'application mesure et compare :
- ⏱️ **Temps de chargement** : Durée d'exécution des requêtes
- 💾 **Consommation mémoire** : Mémoire utilisée pendant le chargement
- 📊 **Fluidité de l'interface** : Réactivité de l'application
- 📈 **Nombre d'éléments chargés** : Efficacité de la pagination

## 🏗️ Architecture

### Technologies utilisées
- **Kotlin** : Langage de programmation
- **Jetpack Compose** : Framework UI moderne
- **Room Database** : Couche d'abstraction SQLite
- **Coroutines** : Programmation asynchrone
- **ViewModel & StateFlow** : Gestion d'état

### Structure du projet

```
app/src/main/java/com/example/optbd/
├── data/
│   ├── Product.kt              # Entité de données avec index
│   ├── ProductDao.kt           # Interface d'accès aux données
│   ├── AppDatabase.kt          # Configuration Room
│   └── ProductRepository.kt    # Logique métier et cache
├── utils/
│   ├── PerformanceMetrics.kt   # Mesure des performances
│   └── DataGenerator.kt        # Génération de données de test
├── viewmodel/
│   └── ProductViewModel.kt     # Gestion de l'état UI
├── ui/
│   ├── components/
│   │   ├── ProductCard.kt      # Carte produit
│   │   └── PerformanceMetricsCard.kt  # Affichage des métriques
│   └── screens/
│       └── ProductListScreen.kt  # Écran principal
└── MainActivity.kt             # Point d'entrée
```

## 🚀 Utilisation

### 1. Initialisation
1. Lancez l'application
2. Cliquez sur **"Initialiser la base de données"**
3. Choisissez le nombre de produits (recommandé : 10 000)
4. Attendez la fin de l'initialisation

### 2. Test du mode NON OPTIMISÉ
1. Désactivez le switch **"Mode d'optimisation"** (rouge)
2. Cliquez sur **"Charger les données"**
3. Observez les métriques :
   - ⏱️ Temps de chargement élevé (plusieurs secondes)
   - 💾 Consommation mémoire importante
   - 🐌 Interface qui peut se bloquer

### 3. Test du mode OPTIMISÉ
1. Activez le switch **"Mode d'optimisation"** (vert)
2. Cliquez sur **"Charger les données"**
3. Observez les métriques :
   - ⚡ Temps de chargement rapide (< 100ms)
   - 💚 Consommation mémoire réduite
   - 🚀 Interface fluide et réactive

### 4. Fonctionnalités supplémentaires
- **Filtrage par catégorie** : Testez avec différentes catégories
- **Pagination** : Naviguez entre les pages
- **Comparaison** : Alternez entre les deux modes pour voir la différence

## 📊 Optimisations implémentées

### 1. Index de base de données
```kotlin
@Entity(
    tableName = "products",
    indices = [Index(value = ["category"]), Index(value = ["price"])]
)
```
Les index accélèrent les recherches sur les colonnes `category` et `price`.

### 2. Pagination
```kotlin
@Query("SELECT * FROM products LIMIT :limit OFFSET :offset")
suspend fun getProductsPaginated(limit: Int, offset: Int): List<Product>
```
Charge seulement 20 produits à la fois au lieu de tous les charger.

### 3. Cache local
```kotlin
private val cache = mutableMapOf<String, List<Product>>()
```
Stocke les résultats en mémoire pour éviter les requêtes répétées.

### 4. Requêtes ciblées
```kotlin
@Query("SELECT * FROM products WHERE category = :category LIMIT :limit OFFSET :offset")
```
Filtre directement dans la base de données au lieu de charger tout puis filtrer.

## 📈 Résultats attendus

### Mode NON OPTIMISÉ (10 000 produits)
- ⏱️ Temps : 2000-5000 ms
- 💾 Mémoire : 50-100 MB
- 📦 Éléments : 10 000 (tous chargés)

### Mode OPTIMISÉ (10 000 produits)
- ⏱️ Temps : 50-200 ms
- 💾 Mémoire : 5-15 MB
- 📦 Éléments : 20 (pagination)

**Amélioration : ~95% plus rapide et ~85% moins de mémoire !**

## 🔧 Configuration requise

- Android Studio Otter 2 Feature Drop ou supérieur
- Android SDK 24 (Android 7.0) minimum
- Android SDK 36 (cible)
- Kotlin 2.0.21
- Gradle 8.13.2

## 📝 Dépendances principales

```kotlin
// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Jetpack Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose")
```

## 🎓 Concepts démontrés

1. **Indexation** : Améliore les performances de recherche
2. **Pagination** : Réduit la charge mémoire
3. **Cache** : Évite les requêtes répétées
4. **Requêtes optimisées** : Filtrage côté base de données
5. **Mesure de performance** : Monitoring en temps réel
6. **Architecture MVVM** : Séparation des responsabilités

## 🐛 Dépannage

### L'application ne démarre pas
- Vérifiez que toutes les dépendances sont synchronisées
- Nettoyez et reconstruisez le projet : `Build > Clean Project` puis `Build > Rebuild Project`

### Les métriques ne s'affichent pas
- Assurez-vous d'avoir initialisé la base de données
- Cliquez sur "Charger les données" après avoir choisi un mode

### Performances similaires entre les deux modes
- Augmentez le nombre de produits (essayez 50 000)
- Testez sur un appareil réel plutôt qu'un émulateur

## 📚 Ressources

- [Room Database Documentation](https://developer.android.com/training/data-storage/room)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Database Performance Best Practices](https://developer.android.com/topic/performance/sqlite-performance-best-practices)

## 👨‍💻 Auteur

Projet de démonstration pour l'optimisation des bases de données mobiles.

## 📄 Licence

Ce projet est à des fins éducatives et de démonstration.
