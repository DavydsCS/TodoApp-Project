# Documentation du flux de mise à jour du statut d'une tâche - Todo App

Ce document explique précisément comment le statut (complété / non complété) d'une tâche est modifié, depuis le clic utilisateur sur la Checkbox jusqu'à la sauvegarde dans SharedPreferences et l'actualisation de l'interface.

Tous les extraits de code proviennent **directement du projet réellement implémenté**.

---

## 1. Fonctionnement global

Quand l'utilisateur coche ou décoche la Checkbox d'une tâche dans la liste, la suite suivante se produit :

1. L'utilisateur clique sur la Checkbox.
2. Un listener (`setOnCheckedChangeListener`) détecte le changement.
3. Le listener récupère l'identifiant de la tâche concernée (`task.id`).
4. La fonction `updateTaskStatus()` du repository est appelée.
5. Le repository retrouve la tâche via `getTaskById()`.
6. Le statut de complétion est modifié (`isCompleted` inversé).
7. Les nouvelles données sont sauvegardées dans `SharedPreferences`.
8. L'interface est actualisée pour afficher le nouveau statut (la liste est rechargée).

---

## 2. Diagramme du flux

```
[Utilisateur] clique sur la Checkbox
         |
         v
[TaskAdapter.TaskViewHolder.bind]
   - setOnCheckedChangeListener détecte le changement
   - récupère task.id et la nouvelle valeur isChecked
         |
         v
appelle repository.updateTaskStatus(task.id, isChecked)
         |
         v
[TaskRepository.updateTaskStatus]
   - getTaskById(id) retrouve la tâche existante
   - copy(isCompleted = isChecked) crée la tâche mise à jour
   - saveTask(task) persiste dans SharedPreferences
         |
         v
[SharedPreferences] écriture des nouvelles données
         |
         v
[TaskListActivity.onResume -> loadTasks]
   - recharge la liste depuis le repository
   - recrée l'Adapter avec les tâches à jour
         |
         v
[RecyclerView] affiche le nouveau statut (Checkbox cochée/décochée,
               texte barré si terminée)
```

---

## 3. Classes impliquées

| Classe | Rôle dans le flux |
|--------|-------------------|
| `ui.TaskListActivity` | Affiche la liste, crée l'Adapter avec un callback de changement de statut, recharge la liste au retour sur l'écran (`onResume`). |
| `adapter.TaskAdapter` (+ `TaskViewHolder`) | Lie chaque tâche à sa ligne XML (`item_task.xml`). Pose le listener sur la Checkbox et récupère l'identifiant de la tâche. |
| `repository.TaskRepository` | Centralise l'accès aux données. Trouve la tâche, modifie son statut et persiste dans SharedPreferences. |
| `model.Task` | Modèle de données d'une tâche. Contient le champ `isCompleted` et la méthode `toggleCompleted()`. |

---

## 4. Fonctions impliquées

| Fonction | Classe | Rôle |
|----------|--------|------|
| `TaskListActivity.onCreate` | TaskListActivity | Configure le RecyclerView et l'Adapter en passant le callback `onStatusChanged`. |
| `TaskAdapter.TaskViewHolder.bind` | TaskAdapter | Pose le `setOnCheckedChangeListener` sur la Checkbox et appelle le repository. |
| `TaskRepository.updateTaskStatus` | TaskRepository | Point d'entrée du changement de statut. |
| `TaskRepository.getTaskById` | TaskRepository | Retrouve la tâche par son identifiant. |
| `TaskRepository.saveTask` (privé) | TaskRepository | Écrit les champs de la tâche dans SharedPreferences. |
| `TaskListActivity.onResume` / `loadTasks` | TaskListActivity | Recharge la liste et actualise l'interface. |

---

## 5. Extraits de code réels et explications

### 5.1 Étape 1-2 : L'utilisateur clique, le listener détecte le changement

Dans `TaskAdapter`, chaque ligne de tâche est liée dans `TaskViewHolder.bind(...)`. La Checkbox reçoit un listener :

```kotlin
// Fichier : adapter/TaskAdapter.kt (méthode bind)
binding.taskCheckbox.setOnCheckedChangeListener(null) // évite les appels parasites lors du bind
binding.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
    // Étape 4 : appel du repository
    repository.updateTaskStatus(task.id, isChecked)
    // Notification vers l'activité (callback)
    onStatusChanged(task.copy(isCompleted = isChecked))
}
```

**Explication :**
- `binding.taskCheckbox` est la Checkbox du layout `item_task.xml`.
- `setOnCheckedChangeListener` est appelé à chaque modification de l'état coché/décoché.
- `task.id` est l'identifiant unique de la tâche concernée (récupéré depuis l'objet `Task` lié à la ligne).
- `isChecked` est la nouvelle valeur booléenne du statut de complétion.

---

### 5.2 Étape 3-4 : Récupération de l'identifiant et appel de updateTaskStatus

L'identifiant provient directement de l'objet `Task` manipulé par l'adapter (`task.id`). Le repository est exposé via l'instance singleton :

```kotlin
// Fichier : repository/TaskRepository.kt
fun updateTaskStatus(id: Long, isCompleted: Boolean): Task? {
    val existing = getTaskById(id) ?: return null   // Étape 5
    val updated = existing.copy(isCompleted = isCompleted) // Étape 6
    saveTask(updated)                                 // Étape 7
    return updated
}
```

**Explication :**
- `id` est l'identifiant de la tâche (type `Long`).
- `isCompleted` est la nouvelle valeur du statut de complétion.

---

### 5.3 Étape 5 : Le repository retrouve la tâche

```kotlin
// Fichier : repository/TaskRepository.kt
fun getTaskById(id: Long): Task? {
    val title = prefs.getString(keyTitle(id), null) ?: return null
    val description = prefs.getString(keyDescription(id), "") ?: ""
    val creationDate = prefs.getString(keyCreationDate(id), "") ?: ""
    val endDate = prefs.getString(keyEndDate(id), "") ?: ""
    val status = prefs.getString(keyStatus(id), "À faire") ?: "À faire"
    val isCompleted = prefs.getBoolean(keyIsCompleted(id), false)
    return Task(id, title, description, creationDate, endDate, status, isCompleted)
}
```

**Explication :**
- La tâche est reconstruite à partir des valeurs stockées dans `SharedPreferences` (clés préfixées par `task_<id>_`).
- Si la tâche n'existe pas, la fonction retourne `null`.

---

### 5.4 Étape 6 : Le statut est modifié

```kotlin
val updated = existing.copy(isCompleted = isCompleted)
```

**Explication :**
- `Task` est une `data class`, donc `copy()` crée une nouvelle instance identique à l'originale, à l'exception du champ `isCompleted` qui prend la nouvelle valeur.
- C'est ce principe d'immutabilité qui garantit que seul le statut change, les autres champs (titre, date, ...) étant conservés.

---

### 5.5 Étape 7 : Sauvegarde dans SharedPreferences

```kotlin
// Fichier : repository/TaskRepository.kt (méthode privée saveTask)
private fun saveTask(task: Task) {
    val editor = prefs.edit()
    editor.putString(keyTitle(task.id), task.title)
    editor.putString(keyDescription(task.id), task.description)
    editor.putString(keyCreationDate(task.id), task.creationDate)
    editor.putString(keyEndDate(task.id), task.endDate)
    editor.putString(keyStatus(task.id), task.status)
    editor.putBoolean(keyIsCompleted(task.id), task.isCompleted)  // <-- écriture du statut

    val ids = getTaskIds()
    if (task.id !in ids) {
        editor.putString(KEY_TASK_IDS, (ids + task.id).joinToString(","))
    }

    editor.apply()  // écriture asynchrone dans SharedPreferences
}
```

**Explication :**
- `editor.putBoolean(keyIsCompleted(task.id), task.isCompleted)` écrit la nouvelle valeur de complétion sous la clé `task_<id>_isCompleted`.
- `editor.apply()` persiste les données de manière asynchrone (ne bloque pas l'interface).
- Les tâches survivent donc à la fermeture de l'application.

---

### 5.6 Étape 8 : Actualisation de l'interface

L'interface est actualisée lorsque l'utilisateur revient sur l'écran de liste (ou immédiatement via le callback). Dans `TaskListActivity` :

```kotlin
// Fichier : ui/TaskListActivity.kt
override fun onResume() {
    super.onResume()
    loadTasks()
}

private fun loadTasks() {
    val tasks = repository.getTasks()
    adapter = TaskAdapter(
        tasks = tasks,
        repository = repository,
        onTaskClick = ::openTaskDetail,
        onStatusChanged = ::onTaskStatusChanged,
        onDeleteClicked = ::deleteTask
    )
    binding.recyclerView.adapter = adapter

    val isEmpty = tasks.isEmpty()
    binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    binding.emptyContainer.visibility = if (isEmpty) View.VISIBLE else View.GONE
}
```

**Explication :**
- `onResume()` est appelé à chaque fois que l'activité redevient visible.
- `loadTasks()` recharge toutes les tâches depuis le repository (qui lit SharedPreferences).
- L'adapter est recréé avec la liste mise à jour, donc le `RecyclerView` affiche le nouveau statut (Checkbox cochée, texte barré si terminée).

Le callback `onStatusChanged` est également déclenché depuis l'adapter, mais l'actualisation visuelle effective repose sur le rechargement de la liste (`loadTasks`).

---

## 6. Cheminement complet (résumé des appels entre classes)

```
TaskListActivity
  └─ crée TaskAdapter avec onStatusChanged = ::onTaskStatusChanged

TaskAdapter.TaskViewHolder.bind
  └─ Checkbox.setOnCheckedChangeListener { _, isChecked ->
         TaskRepository.getInstance(context).updateTaskStatus(task.id, isChecked)
     }

TaskRepository.updateTaskStatus(id, isCompleted)
  ├─ getTaskById(id)              -> lit SharedPreferences, retrouve la tâche
  ├─ existing.copy(...)           -> modifie isCompleted
  └─ saveTask(updated)            -> écrit dans SharedPreferences (editor.apply())

SharedPreferences (disque)
  └─ clé task_<id>_isCompleted = nouvelle valeur

TaskListActivity.onResume()
  └─ loadTasks()
       ├─ repository.getTasks()   -> relit toutes les tâches de SharedPreferences
       └─ recrée l'Adapter + RecyclerView -> affichage du nouveau statut
```

---

## 7. Preuves de persistance

Comme le stockage repose sur `SharedPreferences` (fichier XML privé de l'application), les données sont écrites sur le disque à chaque `editor.apply()`. Par conséquent :

- Après un changement de statut, si l'application est fermée puis rouverte, `TaskListActivity.onResume()` recharge les tâches depuis `SharedPreferences` et l'état de complétion est conservé.
- Aucun serveur, aucune base de données SQLite, et aucune connexion réseau ne sont impliqués.
