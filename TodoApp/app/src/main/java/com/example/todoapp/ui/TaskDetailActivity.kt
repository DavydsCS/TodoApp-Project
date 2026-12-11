package com.example.todoapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.R
import com.example.todoapp.databinding.ActivityTaskDetailBinding
import com.example.todoapp.model.Task
import com.example.todoapp.repository.TaskRepository

/**
 * Écran 2 : Détails d'une tâche.
 *
 * Rôle :
 * - Affiche les informations complètes d'une tâche : titre, description,
 *   date de création, date de fin, statut et état de complétion.
 * - Permet de modifier la tâche via un bouton "Modifier" qui ouvre
 *   AddTaskActivity en mode édition (pré-rempli avec les données existantes).
 * - Permet de supprimer la tâche via un bouton "Supprimer".
 * - Un bouton "Retour" ramène à la liste des tâches.
 *
 * La réception de l'identifiant de la tâche se fait par Intent extra
 * ("task_id"). La lecture des données est déléguée au TaskRepository.
 */
class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private lateinit var repository: TaskRepository
    private var taskId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository.getInstance(this)

        // Récupère l'identifiant de la tâche transmis par l'intent
        taskId = intent.getLongExtra("task_id", -1)
        if (taskId == -1L) {
            Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadTask()

        // Bouton retour vers la liste
        binding.btnBack.setOnClickListener { finish() }

        // Bouton modifier -> ouvre l'écran d'ajout en mode édition
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java).apply {
                putExtra("task_id", taskId)
            }
            startActivity(intent)
        }

        // Bouton supprimer
        binding.btnDelete.setOnClickListener {
            repository.deleteTask(taskId)
            Toast.makeText(this, "Tâche supprimée", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadTask() {
        val task: Task? = repository.getTaskById(taskId)
        if (task == null) {
            Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.detailTitle.text = task.title
        binding.detailDescription.text = if (task.description.isNotEmpty()) task.description else "(aucune description)"
        binding.detailCreationDate.text = if (task.creationDate.isNotEmpty()) task.creationDate else "(non renseignée)"
        binding.detailEndDate.text = if (task.endDate.isNotEmpty()) task.endDate else "(aucune échéance)"
        binding.detailStatus.text = task.status
        binding.detailCompleted.text = if (task.isCompleted) "Terminée" else "En cours / À faire"
    }
}
