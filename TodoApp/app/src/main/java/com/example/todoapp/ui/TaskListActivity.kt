package com.example.todoapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.R
import com.example.todoapp.adapter.TaskAdapter
import com.example.todoapp.databinding.ActivityTaskListBinding
import com.example.todoapp.model.Task
import com.example.todoapp.repository.TaskRepository

/**
 * Écran 1 : Liste des tâches.
 *
 * Rôle :
 * - Affiche l'ensemble des tâches enregistrées dans un RecyclerView.
 * - Chaque ligne affiche : une Checkbox (statut), le titre, la date,
 *   et un bouton de suppression.
 * - Clic sur une ligne : ouvre les détails de la tâche (TaskDetailActivity).
 * - Clic sur le bouton "+" (FAB) : ouvre l'écran d'ajout (AddTaskActivity).
 * - La liste est rechargée à chaque retour sur cet écran (onResume) afin de
 *   refléter les modifications (ajout, modification, suppression, changement
 *   de statut) effectuées ailleurs.
 *
 * Aucune logique de persistance n'est présente ici : elle est déléguée
 * entièrement au TaskRepository.
 */
class TaskListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskListBinding
    private lateinit var repository: TaskRepository
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository.getInstance(this)

        // Configuration du RecyclerView
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TaskAdapter(
            tasks = emptyList(),
            repository = repository,
            onTaskClick = ::openTaskDetail,
            onStatusChanged = ::onTaskStatusChanged,
            onDeleteClicked = ::deleteTask
        )
        binding.recyclerView.adapter = adapter

        // Bouton d'ajout de tâche
        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            startActivity(intent)
        }

        // Chargement initial de la liste
        loadTasks()
    }

    /**
     * Recharge la liste à chaque reprise de l'écran pour s'assurer que
     * les données affichées sont à jour (persistance respectée).
     */
    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        val tasks = repository.getTasks()
        // On recrée l'adapter avec la nouvelle liste (simple et lisible)
        adapter = TaskAdapter(
            tasks = tasks,
            repository = repository,
            onTaskClick = ::openTaskDetail,
            onStatusChanged = ::onTaskStatusChanged,
            onDeleteClicked = ::deleteTask
        )
        binding.recyclerView.adapter = adapter

        // Gestion de l'état vide
        val isEmpty = tasks.isEmpty()
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.emptyContainer.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun openTaskDetail(task: Task) {
        val intent = Intent(this, TaskDetailActivity::class.java).apply {
            putExtra("task_id", task.id)
        }
        startActivity(intent)
    }

    /** Callback appelé quand le statut d'une tâche change (checkbox). */
    private fun onTaskStatusChanged(_unusedTask: Task) {
        // L'interface est actualisée par le rechargement de la liste (loadTasks dans onResume).
    }

    private fun deleteTask(taskId: Long) {
        repository.deleteTask(taskId)
        loadTasks()
        Toast.makeText(this, "Tâche supprimée", Toast.LENGTH_SHORT).show()
    }
}
