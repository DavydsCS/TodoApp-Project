package com.example.todoapp.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.todoapp.model.Task
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

/**
 * Repository centralisant toutes les opérations sur les tâches.
 *
 * Rôle :
 * - Fournit une unique porte d'entrée pour la lecture et l'écriture des tâches.
 * - Isole le reste de l'application du mécanisme de persistance (SharedPreferences).
 * - Garantit la persistance des données après fermeture et réouverture de l'application.
 *
 * Mise en œuvre de la persistance :
 * - La liste des identifiants de tâches est stockée sous la clé "task_ids"
 *   (chaîne séparée par des virgules).
 * - Chaque tâche est stockée individuellement sous des clés préfixées par "task_<id>_"
 *   suivies du nom du champ (title, description, ...).
 *
 * Cette approche ne nécessite aucune bibliothèque externe (aucun convertisseur JSON)
 * et ne utilise aucune base de données.
 */
class TaskRepository private constructor(private val context: Context) {

    companion object {
        @Volatile private var instance: TaskRepository? = null

        private const val PREFS_NAME = "todoapp_prefs"

        private const val KEY_TASK_IDS = "task_ids"
        private const val KEY_NEXT_ID = "next_task_id"

        /**
         * Retourne l'instance singleton du repository.
         * Le Context doit être un ApplicationContext pour éviter les fuites de mémoire.
         */
        fun getInstance(context: Context): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    // ==================== Clés SharedPreferences ====================

    private fun keyTitle(id: Long) = "task_${id}_title"
    private fun keyDescription(id: Long) = "task_${id}_description"
    private fun keyCreationDate(id: Long) = "task_${id}_creationDate"
    private fun keyEndDate(id: Long) = "task_${id}_endDate"
    private fun keyStatus(id: Long) = "task_${id}_status"
    private fun keyIsCompleted(id: Long) = "task_${id}_isCompleted"

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // ==================== Opérations CRUD ====================

    /**
     * Ajoute une nouvelle tâche et lui assigne un identifiant unique.
     * La tâche est immédiatement persistée dans SharedPreferences.
     *
     * @param task la tâche à ajouter (sans id, ou avec un id ignoré)
     * @return la tâche avec son identifiant attribué
     */
    fun addTask(task: Task): Task {
        val newId = getNextId()
        val now = currentDate()
        val savedTask = task.copy(
            id = newId,
            creationDate = if (task.creationDate.isNotEmpty()) task.creationDate else now
        )
        saveTask(savedTask)
        return savedTask
    }

    /**
     * Retourne la liste de toutes les tâches, triées par identifiant décroissant
     * (les plus récentes en premier).
     */
    fun getTasks(): List<Task> {
        val ids = getTaskIds()
        return ids.mapNotNull { getTaskById(it) }.sortedByDescending { it.id }
    }

    /**
     * Retourne la tâche correspondant à l'identifiant donné, ou null si inexistante.
     */
    fun getTaskById(id: Long): Task? {
        val title = prefs.getString(keyTitle(id), null) ?: return null
        val description = prefs.getString(keyDescription(id), "") ?: ""
        val creationDate = prefs.getString(keyCreationDate(id), "") ?: ""
        val endDate = prefs.getString(keyEndDate(id), "") ?: ""
        val status = prefs.getString(keyStatus(id), "À faire") ?: "À faire"
        val isCompleted = prefs.getBoolean(keyIsCompleted(id), false)
        return Task(id, title, description, creationDate, endDate, status, isCompleted)
    }

    /**
     * Met à jour une tâche existante dans SharedPreferences.
     * Ne fait rien si la tâche n'existe pas.
     */
    fun updateTask(task: Task) {
        if (getTaskById(task.id) == null) return
        saveTask(task)
    }

    /**
     * Modifie uniquement le statut de complétion d'une tâche.
     *
     * Flux de mise à jour du statut :
     *   1. Récupère la tâche existante via getTaskById(id).
     *   2. Inverse son indicateur isCompleted.
     *   3. Persiste la nouvelle valeur dans SharedPreferences.
     *   4. Retourne la tâche mise à jour (ou null si introuvable).
     *
     * @param id identifiant de la tâche
     * @param isCompleted nouvelle valeur du statut de complétion
     * @return la tâche mise à jour, ou null si elle n'existe pas
     */
    fun updateTaskStatus(id: Long, isCompleted: Boolean): Task? {
        val existing = getTaskById(id) ?: return null
        val updated = existing.copy(isCompleted = isCompleted)
        saveTask(updated)
        return updated
    }

    /**
     * Supprime une tâche de SharedPreferences (ses champs et son identifiant).
     */
    fun deleteTask(id: Long) {
        val editor = prefs.edit()
        editor.remove(keyTitle(id))
        editor.remove(keyDescription(id))
        editor.remove(keyCreationDate(id))
        editor.remove(keyEndDate(id))
        editor.remove(keyStatus(id))
        editor.remove(keyIsCompleted(id))

        // Retire l'id de la liste des identifiants
        val ids = getTaskIds().filter { it != id }
        editor.putString(KEY_TASK_IDS, ids.joinToString(","))
        editor.apply()
    }

    // ==================== Méthodes privées ====================

    private fun saveTask(task: Task) {
        val editor = prefs.edit()
        editor.putString(keyTitle(task.id), task.title)
        editor.putString(keyDescription(task.id), task.description)
        editor.putString(keyCreationDate(task.id), task.creationDate)
        editor.putString(keyEndDate(task.id), task.endDate)
        editor.putString(keyStatus(task.id), task.status)
        editor.putBoolean(keyIsCompleted(task.id), task.isCompleted)

        // Ajoute l'id à la liste s'il n'y est pas déjà
        val ids = getTaskIds()
        if (task.id !in ids) {
            editor.putString(KEY_TASK_IDS, (ids + task.id).joinToString(","))
        }

        editor.apply()
    }

    private fun getTaskIds(): List<Long> {
        val ids = prefs.getString(KEY_TASK_IDS, null) ?: return emptyList()
        return if (ids.isBlank()) emptyList()
        else ids.split(",").filter { it.isNotBlank() }.map { it.toLong() }
    }

    private fun getNextId(): Long {
        return prefs.getLong(KEY_NEXT_ID, 1).also { next ->
            prefs.edit().putLong(KEY_NEXT_ID, next + 1).apply()
        }
    }

    private fun currentDate(): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }

    /**
     * Sauvegarde toutes les tâches de manière asynchrone (utilisé si besoin
     * pour éviter de bloquer le thread principal lors de grosses écritures).
     */
    fun saveAllAsync(tasks: List<Task>) {
        thread(isDaemon = true) {
            tasks.forEach { saveTask(it) }
        }
    }
}
