# Todo App - Application de gestion de tâches (Android, Kotlin, XML)

## 1. Présentation du projet

**Todo App** est une application mobile Android de gestion de tâches développée en **Kotlin** avec des interfaces en **XML**, dans le cadre d'un projet académique.

Elle permet à un utilisateur de créer, consulter, modifier, supprimer et suivre l'avancement de ses tâches. Les données sont conservées localement grâce à **SharedPreferences**, de sorte que les tâches restent disponibles après la fermeture et la réouverture de l'application.

Aucune base de données n'est utilisée. Aucune bibliothèque **Jetpack Compose** n'est utilisée : toutes les interfaces sont conçues en XML classique.

## 2. Objectifs de l'application

- Offrir une interface simple et moderne pour gérer une liste de tâches (TODO).
- Permettre le suivi du statut de chaque tâche (terminée / non terminée).
- Persister les données en local pour qu'elles survivent au redémarrage de l'application.
- Servir de support pédagogique illustrant une séparation claire entre interface, logique métier et gestion des données.

## 3. Fonctionnalités

| Écran | Fonctionnalités |
|-------|-----------------|
| **Liste des tâches** | Afficher toutes les tâches ; ajouter une tâche ; marquer une tâche comme terminée/non terminée (Checkbox) ; supprimer une tâche ; ouvrir les détails d'une tâche en cliquant dessus. |
| **Détails d'une tâche** | Afficher le titre, la description, la date de création, la date de fin, le statut et l'état de complétion ; modifier une tâche ; supprimer une tâche ; revenir à la liste. |
| **Ajouter / Modifier une tâche** | Formulaire de saisie (titre, description, date de fin via sélecteur, statut via liste déroulante) ; validation des champs obligatoires ; enregistrement d'une nouvelle tâche ou mise à jour d'une tâche existante. |

Fonctionnement transversal :
- Conservation des données après fermeture / redémarrage (SharedPreferences).
- Message d'état quand la liste est vide.
- Navigation entre les trois écrans via Intents.

## 4. Technologies utilisées

| Technologie | Rôle |
|-------------|------|
| **Kotlin** | Langage de programmation (1.8 JVM target). |
| **XML** | Tous les layouts d'interface utilisateur (aucun Jetpack Compose). |
| **Android SDK** | API 37 (compileSdk), minSdk 24, targetSdk 37. |
| **AndroidX** | AppCompat, Material Components, RecyclerView, ConstraintLayout, Core KTX. |
| **SharedPreferences** | Persistance locale des tâches (aucune base de données). |
| **Gradle (Kotlin DSL)** | Build et gestion des dépendances (AGP 8.5.0, Gradle 8.7). |
| **ViewBinding** | Accès typé aux vues depuis le code Kotlin. |

## 5. Prérequis

- **Android Studio** (version récente et stable, par exemple Giraffe / Hedgehog ou plus récent).
- **JDK 17 ou 21** (Android Studio l'inclut généralement).
- **Android SDK** avec :
  - SDK Platform Android 37 (API 37),
  - Android SDK Build-Tools (34.0.0 ou plus récent).
- Un émulateur Android ou un appareil physique en mode débogage USB.

## 6. Instructions d'installation

### 6.1 Récupérer le projet
Le dossier `TodoApp` est un projet Android complet, prêt à être ouvert. Aucune étape de génération initiale n'est requise (les fichiers de configuration Gradle, le manifeste, les sources Kotlin et les ressources XML sont déjà présents).

### 6.2 Ouvrir dans Android Studio
1. Lancer Android Studio.
2. Choisir **Open** et sélectionner le dossier `TodoApp`.
3. Attendre que Gradle synchronise le projet (la première fois, Gradle télécharge automatiquement la distribution spécifiée dans `gradle/wrapper/gradle-wrapper.properties`).
4. Vérifier que le SDK Android pointe vers `~/Library/Android/sdk` (déclaré dans `local.properties`).

### 6.3 Exécuter l'application
1. Sélectionner un périphérique (émulateur ou appareil physique) dans la barre d'outils d'Android Studio.
2. Cliquer sur **Run** (▶) ou choisir `Run > Run 'app'`.
3. Android Studio compile le projet (tâche `assembleDebug`) et installe l'APK sur le périphérique.

L'APK de debug se trouve après compilation dans :
`app/build/outputs/apk/debug/app-debug.apk`

## 7. Structure des dossiers

```
TodoApp/
├── build.gradle.kts                  # Configuration du projet (dépendances de build)
├── settings.gradle.kts               # Déclaration des modules et dépôts
├── gradle.properties                 # Propriétés Gradle (mémoire, AndroidX, SDK)
├── local.properties                  # Chemin vers le Android SDK (sdk.dir)
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties # Version de Gradle (wrapper)
├── app/
│   ├── build.gradle.kts              # Configuration du module app (SDK, dépendances)
│   ├── proguard-rules.pro            # Règles ProGuard
│   └── src/main/
│       ├── AndroidManifest.xml       # Déclaration des composants et permissions
│       ├── java/com/example/todoapp/
│       │   ├── model/
│       │   │   └── Task.kt           # Modèle de données d'une tâche
│       │   ├── repository/
│       │   │   └── TaskRepository.kt # Gestion centralisée des tâches + SharedPreferences
│       │   ├── ui/
│       │   │   ├── TaskListActivity.kt     # Écran 1 : liste des tâches
│       │   │   ├── TaskDetailActivity.kt   # Écran 2 : détails d'une tâche
│       │   │   └── AddTaskActivity.kt      # Écran 3 : ajouter / modifier une tâche
│       │   └── adapter/
│       │       └── TaskAdapter.kt          # Adapter RecyclerView de la liste
│       └── res/
│           ├── layout/
│           │   ├── activity_task_list.xml  # Écran 1
│           │   ├── item_task.xml           # Ligne d'une tâche (liste)
│           │   ├── activity_task_detail.xml# Écran 2
│           │   └── activity_add_task.xml   # Écran 3
│           ├── drawable/                   # Icônes vectorielles et fonds
│           └── values/
│               ├── colors.xml      # Palette de couleurs
│               ├── strings.xml     # Chaînes de caractères
│               ├── themes.xml      # Thème de l'application
│               └── dimens.xml      # Espacements et dimensions
```

## 8. Description des classes Kotlin

### `model.Task`
Entité de données (data class) représentant une tâche.
Propriétés :
- `id: Long` — identifiant unique
- `title: String` — titre (obligatoire)
- `description: String` — description
- `creationDate: String` — date de création (format "dd/MM/yyyy")
- `endDate: String` — date de fin / échéance
- `status: String` — statut ("À faire", "En cours", "Terminée")
- `isCompleted: Boolean` — état de complétion (checkbox)
Méthodes : `toggleCompleted()` (inverse l'état de complétion), `displaySummary()` (résumé pour l'affichage).

### `repository.TaskRepository`
Singleton centralisant toutes les opérations sur les tâches. Isole la persistance (SharedPreferences) du reste de l'application.
Opérations :
- `addTask(Task): Task` — ajoute une tâche et attribue un identifiant unique
- `getTasks(): List<Task>` — retourne toutes les tâches (les plus récentes d'abord)
- `getTaskById(Long): Task?` — retourne une tâche par son identifiant
- `updateTask(Task)` — met à jour une tâche existante
- `updateTaskStatus(Long, Boolean): Task?` — modifie l'état de complétion d'une tâche
- `deleteTask(Long)` — supprime une tâche
La persistance utilise `SharedPreferences` : une liste d'identifiants (`task_ids`) et les champs de chaque tâche stockés sous des clés `task_<id>_<champ>`.

### `adapter.TaskAdapter`
Adapter `RecyclerView` liant chaque `Task` à la ligne XML `item_task.xml`. Gère les clics sur la Checkbox (changement de statut), sur le bouton supprimer et sur la ligne (ouverture des détails).

### `ui.TaskListActivity`
Écran 1. Affiche la liste des tâches dans un `RecyclerView`. Gère le bouton "+" (ajout), le clic sur une tâche (détails), la suppression et l'affichage d'un message quand la liste est vide. Recharge la liste à chaque reprise (`onResume`).

### `ui.TaskDetailActivity`
Écran 2. Affiche les informations complètes d'une tâche (reçue par Intent extra `task_id`). Propose les boutons Modifier, Supprimer et Retour.

### `ui.AddTaskActivity`
Écran 3. Formulaire d'ajout (ou d'édition si un `task_id` est transmis). Champs : titre, description, date de fin (DatePickerDialog), statut (Spinner). Valide que le titre est renseigné avant enregistrement.

## 9. Description des layouts XML

Voir le document dédié `DOCUMENTATION_INTERFACES_XML.md`.

Résumé :
- `activity_task_list.xml` : écran de liste (Toolbar, RecyclerView, état vide, FloatingActionButton).
- `item_task.xml` : ligne d'une tâche (Checkbox, titre, date, bouton supprimer).
- `activity_task_detail.xml` : écran de détails (carte d'informations + boutons d'action).
- `activity_add_task.xml` : formulaire d'ajout/modification (champs de saisie, sélecteur de date, liste déroulante, bouton enregistrer).

## 10. Fonctionnement du stockage local (SharedPreferences)

Les tâches sont sérialisées manuellement dans `SharedPreferences` (aucun convertisseur JSON, aucune base de données) :

- `task_ids` : liste des identifiants de tâches, séparés par des virgules.
- `next_task_id` : prochain identifiant à attribuer (incrémenté à chaque ajout).
- Pour chaque tâche d'identifiant `X` :
  - `task_X_title`
  - `task_X_description`
  - `task_X_creationDate`
  - `task_X_endDate`
  - `task_X_status`
  - `task_X_isCompleted`

Ainsi, les tâches survivent à la fermeture de l'application et sont rechargées à chaque lancement.

## 11. Auteurs / Contexte

Projet académique de développement mobile Android (Kotlin + XML). Architecture simple et volontairement découpée pour faciliter la compréhension et la maintenance.

---

> **Remarque :** ce projet est conçu pour être importé et compilé dans Android Studio. Il ne nécessite aucune installation de base de données ni de bibliothèque externe supplémentaire au-delà des dépendances AndroidX déclarées dans `app/build.gradle.kts`.

## Présentation vidéo

Découvrez les démonstrations de notre application TodoApp :

- [Vidéo de présentation - Davyds](Videos/PartDavyds.mp4)
- [Vidéo de présentation - Juste](Videos/PartJuste.mp4)
- [Vidéo de présentation de TodoApp](Vidéos/TodoApp.mp4)
