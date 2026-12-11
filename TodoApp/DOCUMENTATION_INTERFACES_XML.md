# Documentation des interfaces XML - Todo App

Ce document décrit chaque fichier de layout XML de l'application, son rôle, les composants principaux utilisés, et sa relation avec les classes Kotlin.

## 1. Fichiers de layout et rôle de chacun

| Fichier | Écran associé | Rôle |
|---------|---------------|------|
| `activity_task_list.xml` | Écran 1 | Affiche la liste des tâches avec un RecyclerView, un message quand la liste est vide et un bouton flottant d'ajout. |
| `item_task.xml` | Écran 1 | Définit l'apparence d'une seule ligne de tâche (Checkbox, titre, date, bouton supprimer). |
| `activity_task_detail.xml` | Écran 2 | Affiche les informations complètes d'une tâche et les boutons d'action (modifier, supprimer, retour). |
| `activity_add_task.xml` | Écran 3 | Formulaire de saisie pour ajouter ou modifier une tâche (titre, description, date de fin, statut, enregistrement). |

## 2. Détail de chaque layout

### 2.1 `activity_task_list.xml` — Écran 1 : Liste des tâches

**Racine :** `CoordinatorLayout` avec un `AppBarLayout` (Toolbar) et un `NestedScrollView`.

**Composants principaux :**
- `Toolbar` — barre d'application avec le titre "Mes tâches" et la couleur primaire.
- `RecyclerView` (`@+id/recyclerView`) — affiche la liste des tâches via `TaskAdapter`.
- `LinearLayout` (`@+id/empty_container`) — conteneur du message d'état vide (image, titre, sous-titre), affiché quand aucune tâche n'existe.
- `TextView` (`@+id/txt_empty_title`) — titre de l'état vide.
- `TextView` (`@+id/txt_empty_subtitle`) — sous-titre incitant à ajouter une tâche.
- `FloatingActionButton` (`@+id/fab_add`) — bouton d'ajout de tâche (ouvre `AddTaskActivity`).

**Relation avec le code Kotlin :**
- Liaison via **ViewBinding** (`ActivityTaskListBinding`).
- Piloté par `TaskListActivity` qui configure le `RecyclerView`, instancie `TaskAdapter`, gère le clic sur le FAB et le rechargement de la liste (`onResume`).

### 2.2 `item_task.xml` — Ligne d'une tâche (utilisée par le RecyclerView)

**Racine :** `LinearLayout` horizontal.

**Composants principaux :**
- `CheckBox` (`@+id/task_checkbox`) — indique si la tâche est terminée. Son clic déclenche `updateTaskStatus()` dans le repository.
- `TextView` (`@+id/task_title`) — titre de la tâche (barré si terminée).
- `TextView` (`@+id/task_date`) — date de création ou date d'échéance.
- `ImageButton` (`@+id/btn_delete`) — icône corbeille pour supprimer la tâche.

**Relation avec le code Kotlin :**
- Liaison via **ViewBinding** (`ItemTaskBinding`).
- Piloté par `TaskAdapter.TaskViewHolder.bind(...)`, qui affecte les textes, écoute le changement de la Checkbox, le clic sur la ligne (détails) et le clic sur le bouton supprimer.

### 2.3 `activity_task_detail.xml` — Écran 2 : Détails d'une tâche

**Racine :** `CoordinatorLayout` avec `AppBarLayout` et `NestedScrollView`.

**Composants principaux :**
- `Toolbar` — titre "Détails de la tâche".
- `MaterialCardView` — carte contenant toutes les informations :
  - `TextView` (`@+id/detail_title`) — titre.
  - `TextView` (`@+id/detail_description`) — description.
  - `TextView` (`@+id/detail_creation_date`) — date de création.
  - `TextView` (`@+id/detail_end_date`) — date de fin.
  - `TextView` (`@+id/detail_status`) — statut.
  - `TextView` (`@+id/detail_completed`) — état de complétion.
- `MaterialButton` (`@+id/btn_edit`) — ouvre l'écran d'ajout en mode édition.
- `MaterialButton` (`@+id/btn_delete`) — supprime la tâche.
- `MaterialButton` (`@+id/btn_back`) — retourne à la liste.

**Relation avec le code Kotlin :**
- Liaison via **ViewBinding** (`ActivityTaskDetailBinding`).
- Piloté par `TaskDetailActivity` qui lit la tâche via `TaskRepository.getTaskById(taskId)` (identifiant reçu par Intent extra `task_id`) et remplit les champs.

### 2.4 `activity_add_task.xml` — Écran 3 : Ajouter / Modifier une tâche

**Racine :** `CoordinatorLayout` avec `AppBarLayout` et `NestedScrollView`.

**Composants principaux :**
- `Toolbar` — titre dynamique ("Nouvelle tâche" ou "Modifier la tâche").
- `TextView` (`@+id/txt_screen_title`) — titre de l'écran.
- `TextInputLayout` + `TextInputEditText` (`@+id/til_title`, `@+id/input_title`) — champ titre (obligatoire).
- `TextInputLayout` + `TextInputEditText` (`@+id/til_description`, `@+id/input_description`) — champ description.
- `LinearLayout` (`@+id/layout_end_date`) — zone cliquable de la date de fin, ouvrant un `DatePickerDialog`.
  - `TextView` (`@+id/txt_end_date`) — date sélectionnée.
- `Spinner` (`@+id/spinner_status`) — liste déroulante des statuts ("À faire", "En cours", "Terminée").
- `MaterialButton` (`@+id/btn_save`) — enregistre la tâche (ajout ou modification).

**Relation avec le code Kotlin :**
- Liaison via **ViewBinding** (`ActivityAddTaskBinding`).
- Piloté par `AddTaskActivity` qui configure le `Spinner`, ouvre le sélecteur de date, valide le titre, et appelle `TaskRepository.addTask()` ou `TaskRepository.updateTask()`.

## 3. Ressources graphiques et valeurs

### Drawable (`res/drawable/`)
- `ic_launcher.xml` / `ic_launcher_round.xml` — icônes de l'application.
- `ic_add.xml`, `ic_delete.xml`, `ic_edit.xml`, `ic_calendar.xml`, `ic_save.xml`, `ic_empty.xml` — icônes vectorielles utilisées dans les interfaces.
- `bg_input_outline.xml` — fond avec bordure et coins arrondis pour le champ date.

### Valeurs (`res/values/`)
- `colors.xml` — palette de couleurs sobres (primaire, fond, texte, états).
- `strings.xml` — toutes les chaînes affichées (libellés, messages, erreurs).
- `themes.xml` — thème `Theme.TodoApp` basé sur `Theme.MaterialComponents.DayNight.NoActionBar`.
- `dimens.xml` — espacements, dimensions de texte et de composants.

## 4. Pourquoi cette séparation a été choisie

1. **Lisibilité et maintenance :** chaque écran a son propre layout XML, ce qui facilite la localisation d'un écran à modifier.
2. **Réutilisation :** `item_task.xml` est un layout dédié à une ligne de liste, utilisé par le `RecyclerView` via `TaskAdapter`.
3. **Séparation des préoccupations :** le code Kotlin (Activities, Adapter, Repository) ne contient aucune définition d'interface. Il se contente de manipuler les vues via ViewBinding et de réagir aux événements utilisateur.
4. **Responsive :** l'utilisation de `ConstraintLayout`-friendly structures, de `weight` dans les `LinearLayout` et de dimensions en `dp`/`sp` permet une adaptation aux différentes tailles d'écran.
5. **Cohérence visuelle :** les couleurs, styles et thèmes sont centralisés dans `res/values/`, garantissant une apparence homogène sur tous les écrans.

## 5. Tableau récapitulatif Layout ↔ Classe Kotlin

| Layout XML | Classe Kotlin | Méthode de liaison |
|------------|---------------|--------------------|
| `activity_task_list.xml` | `TaskListActivity` | `ActivityTaskListBinding` |
| `item_task.xml` | `TaskAdapter` (ViewHolder) | `ItemTaskBinding` |
| `activity_task_detail.xml` | `TaskDetailActivity` | `ActivityTaskDetailBinding` |
| `activity_add_task.xml` | `AddTaskActivity` | `ActivityAddTaskBinding` |
