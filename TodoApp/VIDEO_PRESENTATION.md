# Scénario de présentation vidéo - Todo App (10 minutes, 2 présentateurs)

Ce document est le scénario détaillé de la **vidéo de présentation de 10 minutes** de l'application **Todo App**.  
Il est conçu pour **2 présentateurs** (environ 5 minutes chacun).

À chaque étape, le présentateur montre **l'action à l'écran** ET explique **les fichiers de code et les blocs de code qui la rendent possible**.  
Pour le flux de mise à jour du statut, nous suivons pas à pas les 8 étapes demandées, avec les vrais extraits de code du projet.

---

## Répartition du temps (10 minutes)

| Présentateur | Partie | Durée | Contenu |
|--------------|--------|-------|---------|
| **Présentateur A** | Partie 1 | ~5 min | Intro application, présentation des layouts XML, rôle de chaque fichier, pourquoi ce découpage |
| **Présentateur B** | Partie 2 | ~5 min | Flux de mise à jour du statut d'une tâche (8 étapes, tous les blocs de code) + conclusion |

---

# ============================================================
# PARTIE 1 — Présentateur A (~5 minutes)
# ============================================================

## 1. Introduction — Présentation de l'application (45 secondes)

**À l'écran :** écran d'accueil du téléphone, puis lancement de l'application. L'écran 1 (Liste des tâches) s'affiche.

**Présentateur A :**
> "Bonjour et bienvenue. Nous allons vous présenter l'application **Todo App**, une application de gestion de tâches développée pour Android en **Kotlin**, avec des interfaces en **XML** (sans Jetpack Compose), et sans base de données : les données sont sauvegardées localement via **SharedPreferences**.  
> L'application permet de créer, consulter, modifier, supprimer et suivre ses tâches à travers trois écrans principaux : la liste, les détails et le formulaire d'ajout."

**Action à l'écran :** cliquer sur l'icône de l'application, laisser l'écran de liste s'afficher.

---

## 2. Layout conçu — Code XML (90 secondes)

**À l'écran :** basculer sur Android Studio pour afficher les fichiers de layout dans `app/src/main/res/layout/`.

**Présentateur A :**
> "Toutes les interfaces sont conçues en XML. Voici les quatre fichiers de layout et leur rôle :"

### 2.1 `activity_task_list.xml` — Écran 1 : Liste des tâches

**À l'écran :** ouvrir le fichier `activity_task_list.xml`.

**Présentateur A :**
> "Ce layout définit l'écran principal. Il contient :
> - une `Toolbar` en haut avec le titre de l'application,
> - un `RecyclerView` qui affiche la liste des tâches,
> - un message d'état vide qui s'affiche quand il n'y a aucune tâche,
> - et un `FloatingActionButton` (bouton '+') en bas à droite pour ajouter une tâche."

**Extrait de code (blocs clés) :**
```xml
<!-- Barre d'application -->
<androidx.appcompat.widget.Toolbar
    android:id="@+id/toolbar"
    android:layout_width="match_parent"
    android:layout_height="?attr/actionBarSize"
    android:background="@color/colorPrimary"
    app:title="@string/screen_title_tasks"
    app:titleTextColor="@color/textOnPrimary" />

<!-- Liste des tâches -->
<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/recyclerView"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />

<!-- Message quand la liste est vide -->
<LinearLayout
    android:id="@+id/empty_container"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:visibility="gone">
    ...
</LinearLayout>

<!-- Bouton d'ajout -->
<com.google.android.material.floatingactionbutton.FloatingActionButton
    android:id="@+id/fab_add"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_gravity="bottom|end"
    android:src="@drawable/ic_add" />
```

### 2.2 `item_task.xml` — Ligne d'une tâche dans la liste

**À l'écran :** ouvrir le fichier `item_task.xml`.

**Présentateur A :**
> "Ce layout définit l'apparence d'une seule ligne de tâche. Chaque ligne contient :
> - une `CheckBox` pour indiquer si la tâche est terminée,
> - le titre de la tâche,
> - la date de création ou d'échéance,
> - et un bouton poubelle (`ImageButton`) pour supprimer la tâche."

**Extrait de code :**
```xml
<CheckBox
    android:id="@+id/task_checkbox"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content" />

<TextView
    android:id="@+id/task_title"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:textStyle="bold" />

<TextView
    android:id="@+id/task_date"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />

<ImageButton
    android:id="@+id/btn_delete"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:src="@drawable/ic_delete" />
```

### 2.3 `activity_task_detail.xml` — Écran 2 : Détails d'une tâche

**À l'écran :** ouvrir le fichier `activity_task_detail.xml`.

**Présentateur A :**
> "Ce layout affiche les informations complètes d'une tâche : titre, description, date de création, date de fin, statut et état de complétion. Il propose aussi trois boutons : Modifier, Supprimer et Retour."

**Extrait de code :**
```xml
<com.google.android.material.card.MaterialCardView ...>
    <TextView android:id="@+id/detail_title" ... />
    <TextView android:id="@+id/detail_description" ... />
    <TextView android:id="@+id/detail_creation_date" ... />
    <TextView android:id="@+id/detail_end_date" ... />
    <TextView android:id="@+id/detail_status" ... />
    <TextView android:id="@+id/detail_completed" ... />
</com.google.android.material.card.MaterialCardView>

<com.google.android.material.button.MaterialButton
    android:id="@+id/btn_edit" ... />
<com.google.android.material.button.MaterialButton
    android:id="@+id/btn_delete" ... />
<com.google.android.material.button.MaterialButton
    android:id="@+id/btn_back" ... />
```

### 2.4 `activity_add_task.xml` — Écran 3 : Ajouter / Modifier une tâche

**À l'écran :** ouvrir le fichier `activity_add_task.xml`.

**Présentateur A :**
> "Ce layout est le formulaire de saisie. Il contient :
> - un champ titre (obligatoire),
> - un champ description,
> - une zone cliquable pour choisir la date de fin via un sélecteur de date natif Android (`DatePickerDialog`),
> - une liste déroulante (`Spinner`) pour choisir le statut,
> - et un bouton Enregistrer."

**Extrait de code :**
```xml
<com.google.android.material.textfield.TextInputLayout ...>
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/input_title" ... />
</com.google.android.material.textfield.TextInputLayout>

<Spinner
    android:id="@+id/spinner_status"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />

<com.google.android.material.button.MaterialButton
    android:id="@+id/btn_save"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@string/btn_save" />
```

---

## 3. Pourquoi ce découpage a été choisi (45 secondes)

**À l'écran :** afficher rapidement l'arborescence du projet (`app/src/main/java/...` et `app/src/main/res/layout/`).

**Présentateur A :**
> "Nous avons séparé clairement les responsabilités :
> - **Les Activities** (Kotlin) gèrent le comportement et la navigation entre écrans.
> - **Les layouts XML** définissent uniquement l'apparence visuelle.
> - **L'Adapter** fait le lien entre une ligne visuelle et les données.
> - **Le modèle Task** et le **repository** gèrent les données, indépendamment de l'interface.
>
> Ce découpage rend le code lisible, facile à maintenir, et chaque fichier a un rôle unique. Aucun fichier ne contient à la fois la logique métier et toute l'interface."

**Transition vers le Présentateur B :**
> "Je laisse maintenant la parole à mon collègue pour vous expliquer en détail le flux de mise à jour du statut d'une tâche, avec tous les blocs de code impliqués."

---

# ============================================================
# PARTIE 2 — Présentateur B (~5 minutes)
# ============================================================

## 4. Flux de mise à jour du statut d'une tâche (4 minutes 15 secondes)

**À l'écran :** Écran 1 - Liste des tâches, avec au moins une tâche affichée.

**Présentateur B :**
> "Nous allons maintenant expliquer précisément comment le statut d'une tâche est modifié quand l'utilisateur coche ou décoche la case à cocher. Nous suivons les 8 étapes du flux, et pour chacune nous montrons le vrai code du projet."

---

### Étape 1 — L'utilisateur clique sur la Checkbox

**À l'écran :** Écran de liste. Cliquer sur la Checkbox d'une tâche.

**Présentateur B :**
> "Étape 1 : l'utilisateur clique sur la case à cocher d'une tâche. Cette case est définie dans le layout `item_task.xml` sous l'ID `task_checkbox`."

**Extrait de code :**
```xml
<!-- Fichier : res/layout/item_task.xml -->
<CheckBox
    android:id="@+id/task_checkbox"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="false"
    android:focusableInTouchMode="false"
    android:clickable="true" />
```

---

### Étape 2 — Un listener détecte le changement

**À l'écran :** basculer sur Android Studio, ouvrir `adapter/TaskAdapter.kt`, afficher la méthode `bind` du `TaskViewHolder`.

**Présentateur B :**
> "Étape 2 : un listener est posé sur la Checkbox. Dans `TaskAdapter.kt`, la méthode `bind` de `TaskViewHolder` installe un `setOnCheckedChangeListener` qui se déclenche à chaque changement d'état coché/décoché."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/adapter/TaskAdapter.kt
binding.taskCheckbox.setOnCheckedChangeListener(null) // évite les appels parasites lors du bind
binding.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
    // Étape 4 : appel du repository
    repository.updateTaskStatus(task.id, isChecked)
    // Notification vers l'activité
    onStatusChanged(task.copy(isCompleted = isChecked))
}
```

---

### Étape 3 — Le listener récupère l'identifiant de la tâche

**À l'écran :** rester sur `TaskAdapter.kt`, montrer que `task.id` est utilisé.

**Présentateur B :**
> "Étape 3 : le listener récupère l'identifiant unique de la tâche concernée. Cet identifiant vient de l'objet `Task` lié à la ligne actuelle (`task.id`). C'est ce `id` qui permet de savoir exactement quelle tâche modifier dans le repository."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/adapter/TaskAdapter.kt
repository.updateTaskStatus(task.id, isChecked)
```

---

### Étape 4 — La fonction updateTaskStatus() est appelée

**À l'écran :** basculer sur `repository/TaskRepository.kt`, afficher la méthode `updateTaskStatus`.

**Présentateur B :**
> "Étape 4 : l'adapter appelle la fonction `updateTaskStatus(id, isCompleted)` du `TaskRepository`. C'est le point d'entrée du changement de statut."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/repository/TaskRepository.kt
fun updateTaskStatus(id: Long, isCompleted: Boolean): Task? {
    val existing = getTaskById(id) ?: return null
    val updated = existing.copy(isCompleted = isCompleted)
    saveTask(updated)
    return updated
}
```

---

### Étape 5 — Le repository retrouve la tâche

**À l'écran :** rester sur `TaskRepository.kt`, afficher `getTaskById`.

**Présentateur B :**
> "Étape 5 : le repository retrouve la tâche existante grâce à son identifiant, en lisant les données dans `SharedPreferences`. Si la tâche n'existe pas, la fonction retourne `null`."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/repository/TaskRepository.kt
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

---

### Étape 6 — Le statut est modifié

**À l'écran :** rester sur `TaskRepository.kt`, montrer la ligne `existing.copy(...)`.

**Présentateur B :**
> "Étape 6 : comme `Task` est une `data class`, on utilise `copy()` pour créer une nouvelle instance identique, à l'exception du champ `isCompleted` qui prend la nouvelle valeur. Les autres champs (titre, description, dates, statut) sont conservés."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/repository/TaskRepository.kt
val updated = existing.copy(isCompleted = isCompleted)
```

---

### Étape 7 — Les nouvelles données sont sauvegardées dans SharedPreferences

**À l'écran :** rester sur `TaskRepository.kt`, afficher la méthode privée `saveTask`.

**Présentateur B :**
> "Étape 7 : la méthode privée `saveTask()` écrit les nouvelles données dans `SharedPreferences`. Le champ `isCompleted` est sauvegardé sous la clé `task_<id>_isCompleted`. L'écriture est asynchrone grâce à `editor.apply()`, ce qui ne bloque pas l'interface."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/repository/TaskRepository.kt
private fun saveTask(task: Task) {
    val editor = prefs.edit()
    editor.putString(keyTitle(task.id), task.title)
    editor.putString(keyDescription(task.id), task.description)
    editor.putString(keyCreationDate(task.id), task.creationDate)
    editor.putString(keyEndDate(task.id), task.endDate)
    editor.putString(keyStatus(task.id), task.status)
    editor.putBoolean(keyIsCompleted(task.id), task.isCompleted)  // <-- sauvegarde du statut

    val ids = getTaskIds()
    if (task.id !in ids) {
        editor.putString(KEY_TASK_IDS, (ids + task.id).joinToString(","))
    }

    editor.apply()
}
```

---

### Étape 8 — L'interface est actualisée pour afficher le nouveau statut

**À l'écran :** basculer sur `ui/TaskListActivity.kt`, afficher `onResume` et `loadTasks`.

**Présentateur B :**
> "Étape 8 : enfin, l'interface se rafraîchit. Quand l'utilisateur revient sur l'écran de liste, `TaskListActivity.onResume()` appelle `loadTasks()`, qui recharge toutes les tâches depuis le repository (qui lit `SharedPreferences`) et recrée l'adapter. Le `RecyclerView` affiche alors le nouveau statut : la case est cochée et le texte est barré si la tâche est terminée."

**Extrait de code :**
```kotlin
// Fichier : app/src/main/java/com/example/todoapp/ui/TaskListActivity.kt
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

**Démonstration visuelle finale :** revenir sur l'émulateur, cocher une tâche, montrer que le texte est barré et la case reste cochée, puis fermer et rouvrir l'application pour prouver que le statut est conservé.

---

## 5. Tableau récapitulatif : toutes les classes et fonctions du flux de statut

| Étape | Classe | Fonction / bloc de code | Rôle |
|-------|--------|------------------------|------|
| 1 | `item_task.xml` | `<CheckBox android:id="@+id/task_checkbox" ... />` | Interface visuelle de la case |
| 2 | `TaskAdapter.kt` | `binding.taskCheckbox.setOnCheckedChangeListener { ... }` | Détecte le changement de case |
| 3 | `TaskAdapter.kt` | `task.id` | Récupère l'identifiant de la tâche |
| 4 | `TaskRepository.kt` | `updateTaskStatus(id, isCompleted)` | Point d'entrée du changement |
| 5 | `TaskRepository.kt` | `getTaskById(id)` | Retrouve la tâche dans SharedPreferences |
| 6 | `TaskRepository.kt` | `existing.copy(isCompleted = isCompleted)` | Modifie le statut de complétion |
| 7 | `TaskRepository.kt` | `saveTask(task)` → `editor.putBoolean(...).apply()` | Persiste dans SharedPreferences |
| 8 | `TaskListActivity.kt` | `onResume()` → `loadTasks()` | Recharge la liste et actualise l'affichage |

---

## 6. Conclusion (45 secondes)

**À l'écran :** Écran 1 - Liste des tâches.

**Les deux présentateurs :**
> "Pour conclure, l'application Todo App offre les fonctionnalités essentielles de gestion de tâches : création, lecture, modification, suppression et suivi du statut.  
> Elle repose sur une architecture simple et claire en Kotlin, avec des interfaces en XML, et une persistance locale par SharedPreferences.  
> Merci pour votre attention."

**Action à l'écran :** laisser l'écran de liste affiché quelques instants, puis arrêter l'enregistrement.

---

## Checklist de réalisation

- [ ] Intro application (Présentateur A)
- [ ] Présentation des layouts XML et rôle de chacun (Présentateur A)
  - `activity_task_list.xml`
  - `item_task.xml`
  - `activity_task_detail.xml`
  - `activity_add_task.xml`
- [ ] Explication du découpage du projet (Présentateur A)
- [ ] Flux de mise à jour du statut — 8 étapes avec vrais blocs de code (Présentateur B)
  - Étape 1 : Checkbox cliquée (`item_task.xml`)
  - Étape 2 : Listener (`TaskAdapter.kt`)
  - Étape 3 : Récupération de l'id (`TaskAdapter.kt`)
  - Étape 4 : `updateTaskStatus()` (`TaskRepository.kt`)
  - Étape 5 : `getTaskById()` (`TaskRepository.kt`)
  - Étape 6 : Modification du statut (`TaskRepository.kt`, `copy()`)
  - Étape 7 : Sauvegarde SharedPreferences (`TaskRepository.kt`, `saveTask()`)
  - Étape 8 : Actualisation UI (`TaskListActivity.kt`, `onResume`, `loadTasks`)
- [ ] Démonstration visuelle du statut conservé après redémarrage (Présentateur B)
- [ ] Conclusion commune (les deux présentateurs)

## Conseils techniques pour l'enregistrement

- Désactiver les notifications pendant l'enregistrement.
- Utiliser un émulateur Android Studio ou un appareil physique propre.
- Quand vous citez un fichier, affichez-le brièvement dans Android Studio pour appuyer l'explication.
- Pour le flux de statut, montrez vraiment les blocs de code un par un en suivant les 8 étapes.
- Veiller à ce que le texte saisi et les actions soient bien lisibles (zoom si nécessaire).
- Prévoir une transition fluide entre le Présentateur A et le Présentateur B.
