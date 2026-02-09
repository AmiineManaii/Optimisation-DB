# 🏗️ Architecture de l'Application OptBD

## 📐 Vue d'Ensemble

L'application suit l'architecture **MVVM (Model-View-ViewModel)** recommandée par Google pour Android.

```
┌─────────────────────────────────────────────────────────┐
│                    UI Layer (Compose)                    │
│  ┌─────────────────────────────────────────────────┐   │
│  │         ProductListScreen.kt                     │   │
│  │  - Affichage des produits                        │   │
│  │  - Gestion des interactions utilisateur          │   │
│  └─────────────────────────────────────────────────┘   │
│  ┌──────────────────┐  ┌──────────────────────────┐   │
│  │  ProductCard.kt  │  │ PerformanceMetricsCard   │   │
│  └──────────────────┘  └──────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↕️
┌─────────────────────────────────────────────────────────┐
│                  ViewModel Layer                         │
│  ┌─────────────────────────────────────────────────┐   │
│  │         ProductViewModel.kt                      │   │
│  │  - Gestion de l'état UI (UiState)                │   │
│  │  - Logique de présentation                       │   │
│  │  - Coordination des opérations                   │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↕️
┌─────────────────────────────────────────────────────────┐
│                  Repository Layer                        │
│  ┌─────────────────────────────────────────────────┐   │
│  │         ProductRepository.kt                     │   │
│  │  - Abstraction de la source de données           │   │
│  │  - Gestion du cache                              │   │
│  │  - Logique métier                                │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↕️
┌─────────────────────────────────────────────────────────┐
│                   Data Layer (Room)                      │
│  ┌─────────────────────────────────────────────────┐   │
│  │         AppDatabase.kt                           │   │
│  │  - Configuration Room                            │   │
│  │  - Singleton de la base de données               │   │
│  └─────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────┐   │
│  │         ProductDao.kt                            │   │
│  │  - Requêtes SQL optimisées                       │   │
│  │  - Requêtes SQL non optimisées                   │   │
│  └─────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────┐   │
│  │         Product.kt (Entity)                      │   │
│  │  - Modèle de données                             │   │
│  │  - Définition des index                          │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
                          ↕️
┌─────────────────────────────────────────────────────────┐
│                SQLite Database (Disk)                    │
│              products.db (fichier local)                 │
└─────────────────────────────────────────────────────────┘
```

## 📁 Structure des Fichiers

```
app/src/main/java/com/example/optbd/
│
├── 📱 MainActivity.kt
│   └── Point d'entrée de l'application
│
├── 📊 data/
│   ├── Product.kt
│   │   └── Entité Room avec annotations d'index
│   ├── ProductDao.kt
│   │   └── Interface DAO avec requêtes optimisées/non-optimisées
│   ├── AppDatabase.kt
│   │   └── Configuration de la base de données Room
│   └── ProductRepository.kt
│       └── Couche d'abstraction avec cache
│
├── 🎨 ui/
│   ├── components/
│   │   ├── ProductCard.kt
│   │   │   └── Composant d'affichage d'un produit
│   │   └── PerformanceMetricsCard.kt
│   │       └── Composant d'affichage des métriques
│   ├── screens/
│   │   └── ProductListScreen.kt
│   │       └── Écran principal de l'application
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── 🧠 viewmodel/
│   └── ProductViewModel.kt
│       └── Gestion de l'état et logique de présentation
│
└── 🛠️ utils/
    ├── PerformanceMetrics.kt
    │   └── Mesure et monitoring des performances
    └── DataGenerator.kt
        └── Génération de données de test
```

## 🔄 Flux de Données

### Chargement des Produits (Mode Optimisé)

```
1. UI (ProductListScreen)
   │
   │ Utilisateur clique "Charger les données"
   │
   ↓
2. ViewModel (ProductViewModel)
   │
   │ loadProducts() appelé
   │ Vérifie le mode (optimisé/non-optimisé)
   │
   ↓
3. Repository (ProductRepository)
   │
   │ Vérifie le cache
   │ ├─ Cache hit → Retourne immédiatement
   │ └─ Cache miss → Continue
   │
   ↓
4. DAO (ProductDao)
   │
   │ Exécute la requête SQL avec LIMIT/OFFSET
   │ Utilise les index pour accélérer
   │
   ↓
5. Room Database
   │
   │ Exécute la requête SQLite
   │ Retourne les résultats
   │
   ↓
6. PerformanceMonitor
   │
   │ Mesure le temps d'exécution
   │ Mesure la mémoire utilisée
   │
   ↓
7. ViewModel
   │
   │ Met à jour UiState avec les résultats
   │ Met à jour les métriques de performance
   │
   ↓
8. UI
   │
   │ Recompose avec les nouvelles données
   │ Affiche les produits et les métriques
```

## 🎯 Composants Clés

### 1. Product (Entity)

```kotlin
@Entity(
    tableName = "products",
    indices = [
        Index(value = ["category"]),  // ← Optimisation !
        Index(value = ["price"])       // ← Optimisation !
    ]
)
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val stock: Int,
    val rating: Double,
    val imageUrl: String
)
```

**Rôle :** Définit la structure de la table et les index

### 2. ProductDao (Data Access Object)

```kotlin
@Dao
interface ProductDao {
    // Mode NON OPTIMISÉ
    @Query("SELECT * FROM products")
    suspend fun getAllProductsNonOptimized(): List<Product>

    // Mode OPTIMISÉ
    @Query("SELECT * FROM products LIMIT :limit OFFSET :offset")
    suspend fun getProductsPaginated(limit: Int, offset: Int): List<Product>
}
```

**Rôle :** Définit les requêtes SQL (optimisées et non-optimisées)

### 3. ProductRepository

```kotlin
class ProductRepository(private val productDao: ProductDao) {
    private val cache = mutableMapOf<String, List<Product>>()

    suspend fun getProductsPaginated(page: Int, pageSize: Int): List<Product> {
        val cacheKey = "page_${page}_${pageSize}"

        // Vérifie le cache
        cache[cacheKey]?.let { return it }

        // Sinon, requête et mise en cache
        val products = productDao.getProductsPaginated(pageSize, page * pageSize)
        cache[cacheKey] = products
        return products
    }
}
```

**Rôle :** Gère le cache et abstrait la source de données

### 4. ProductViewModel

```kotlin
class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadProducts() {
        viewModelScope.launch {
            val (products, metrics) = if (isOptimized) {
                loadProductsOptimized()
            } else {
                loadProductsNonOptimized()
            }

            _uiState.value = _uiState.value.copy(
                products = products,
                performanceMetrics = metrics
            )
        }
    }
}
```

**Rôle :** Gère l'état UI et coordonne les opérations

### 5. ProductListScreen (UI)

```kotlin
@Composable
fun ProductListScreen(
    uiState: UiState,
    onLoadProducts: () -> Unit,
    // ...
) {
    // Affiche les métriques
    PerformanceMetricsCard(uiState.performanceMetrics)

    // Affiche la liste
    LazyColumn {
        items(uiState.products) { product ->
            ProductCard(product)
        }
    }
}
```

**Rôle :** Affiche l'interface utilisateur

## 🔍 Patterns Utilisés

### 1. Repository Pattern
- Abstraction de la source de données
- Facilite les tests
- Centralise la logique de cache

### 2. MVVM (Model-View-ViewModel)
- Séparation des responsabilités
- Testabilité
- Réactivité avec StateFlow

### 3. Dependency Injection (Simple)
- ViewModel reçoit Application
- Repository reçoit DAO
- Facilite les tests

### 4. Observer Pattern
- StateFlow pour observer les changements
- UI se met à jour automatiquement
- Unidirectional Data Flow

## ⚡ Optimisations Implémentées

### 1. Index de Base de Données
```kotlin
indices = [Index(value = ["category"]), Index(value = ["price"])]
```
- **Gain :** 10-100x plus rapide sur les recherches
- **Coût :** Légère augmentation de la taille de la BD

### 2. Pagination
```kotlin
LIMIT :limit OFFSET :offset
```
- **Gain :** Mémoire constante (20 produits)
- **Coût :** Requêtes multiples pour naviguer

### 3. Cache en Mémoire
```kotlin
private val cache = mutableMapOf<String, List<Product>>()
```
- **Gain :** Réponse instantanée pour données en cache
- **Coût :** Utilisation de mémoire RAM

### 4. Coroutines
```kotlin
suspend fun loadProducts()
```
- **Gain :** UI non bloquée
- **Coût :** Complexité du code asynchrone

### 5. Requêtes Ciblées
```kotlin
WHERE category = :category LIMIT 20
```
- **Gain :** Filtre côté BD au lieu de mémoire
- **Coût :** Requêtes plus spécifiques

## 📊 Mesure de Performance

### PerformanceMonitor

```kotlin
object PerformanceMonitor {
    inline fun <T> measurePerformance(
        operation: () -> T
    ): Pair<T, PerformanceMetrics> {
        val memoryBefore = measureMemoryUsage()
        val startTime = System.currentTimeMillis()

        val result = operation()

        val endTime = System.currentTimeMillis()
        val memoryAfter = measureMemoryUsage()

        return Pair(result, PerformanceMetrics(
            loadTimeMs = endTime - startTime,
            memoryUsedMb = memoryAfter - memoryBefore
        ))
    }
}
```

**Mesure :**
- ⏱️ Temps d'exécution (millisecondes)
- 💾 Mémoire utilisée (mégaoctets)
- 📦 Nombre d'éléments chargés

## 🎨 UI/UX Design

### Principes
1. **Feedback immédiat** : Métriques en temps réel
2. **Comparaison visuelle** : Couleurs (vert/rouge)
3. **Simplicité** : Interface claire et intuitive
4. **Performance** : LazyColumn pour le scroll

### Composants Material 3
- **Card** : Conteneurs pour produits et métriques
- **Switch** : Toggle optimisation
- **FilterChip** : Sélection de catégorie
- **Button** : Actions principales
- **LazyColumn** : Liste performante

## 🧪 Tests Possibles

### Tests Unitaires
```kotlin
@Test
fun `test pagination returns correct number of items`() {
    val products = repository.getProductsPaginated(0, 20)
    assertEquals(20, products.size)
}
```

### Tests d'Intégration
```kotlin
@Test
fun `test optimized mode is faster than non-optimized`() {
    val timeOptimized = measureTime { loadOptimized() }
    val timeNonOptimized = measureTime { loadNonOptimized() }
    assertTrue(timeOptimized < timeNonOptimized)
}
```

### Tests UI
```kotlin
@Test
fun `test metrics card displays correct values`() {
    composeTestRule.setContent {
        PerformanceMetricsCard(metrics, isOptimized = true)
    }
    composeTestRule.onNodeWithText("50 ms").assertExists()
}
```

## 🚀 Évolutions Possibles

### Fonctionnalités
- [ ] Recherche full-text
- [ ] Tri personnalisé
- [ ] Favoris
- [ ] Synchronisation cloud
- [ ] Mode hors ligne

### Optimisations
- [ ] Index composites
- [ ] Compression des données
- [ ] Prefetching
- [ ] Virtual scrolling
- [ ] Database sharding

### Analytics
- [ ] Graphiques de performance
- [ ] Historique des métriques
- [ ] Export des résultats
- [ ] Comparaison A/B

## 📚 Ressources

- [Room Database](https://developer.android.com/training/data-storage/room)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [MVVM Architecture](https://developer.android.com/topic/architecture)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)

## ✅ Checklist de Qualité

- [x] Architecture MVVM
- [x] Séparation des responsabilités
- [x] Code Kotlin idiomatique
- [x] Coroutines pour l'asynchrone
- [x] StateFlow pour la réactivité
- [x] Room pour la persistance
- [x] Compose pour l'UI
- [x] Material Design 3
- [x] Mesure de performance
- [x] Documentation complète

---

**Cette architecture garantit :**
- 🚀 Performance optimale
- 🧪 Testabilité
- 📈 Scalabilité
- 🔧 Maintenabilité
- 👥 Lisibilité
