package com.example.todoapp.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.R
import com.example.todoapp.databinding.ActivityAddTaskBinding
import com.example.todoapp.model.Task
import com.example.todoapp.repository.TaskRepository
import java.util.*

/**
 * Écran 3 : Ajouter une tâche (ou modifier une tâche existante).
 *
 * Rôle :
 * - Présente un formulaire de saisie : titre, description, date de fin,
 *   statut (liste déroulante).
 * - Valide que le titre est renseigné avant enregistrement.
 * - En mode création : crée une nouvelle tâche via repository.addTask().
 * - En mode édition (task_id transmis) : pré-remplit le formulaire et met
 *   à jour la tâche via repository.updateTask().
 * - La date de fin est choisie via un DatePickerDialog natif Android.
 *
 * Toutes les données sont persistées par le TaskRepository (SharedPreferences).
 */
class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private lateinit var repository: TaskRepository
    private var taskId: Long = -1
    private var isEditMode = false
    private var selectedEndDate: String = ""

    // Statuts proposés dans la liste déroulante
    private val statuses = listOf("À faire", "En cours", "Terminée")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TaskRepository.getInstance(this)

        // Détermine si on est en mode édition (task_id présent)
        taskId = intent.getLongExtra("task_id", -1)
        isEditMode = taskId != -1L

        // Configure la liste déroulante des statuts
        val spinner: Spinner = binding.spinnerStatus
        val adapter = ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            statuses
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        if (isEditMode) {
            binding.txtScreenTitle.text = "Modifier la tâche"
            binding.btnSave.text = "Enregistrer les modifications"
            loadTaskForEdit()
        } else {
            binding.txtScreenTitle.text = "Nouvelle tâche"
            binding.btnSave.text = "Enregistrer"
            // Date du jour par défaut pour la date de fin
            selectedEndDate = currentDate()
            binding.txtEndDate.text = selectedEndDate
        }

        // Clic sur le champ date -> ouvre le sélecteur de date
        binding.layoutEndDate.setOnClickListener { showDatePicker() }

        // Clic sur le bouton enregistrer
        binding.btnSave.setOnClickListener { saveTask() }

        // Bouton retour (flèche de la toolbar / bouton système géré par le manifest)
    }

    private fun loadTaskForEdit() {
        val task = repository.getTaskById(taskId) ?: return
        binding.inputTitle.setText(task.title)
        binding.inputDescription.setText(task.description)
        selectedEndDate = task.endDate
        binding.txtEndDate.text = if (task.endDate.isNotEmpty()) task.endDate else currentDate()
        // Sélectionne le statut actuel dans le spinner
        val position = statuses.indexOf(task.status)
        binding.spinnerStatus.setSelection(if (position >= 0) position else 0)
    }

    /** Ouvre le DatePickerDialog natif pour choisir la date de fin. */
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val cal = Calendar.getInstance()
            cal.set(selectedYear, selectedMonth, selectedDay)
            val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            selectedEndDate = sdf.format(cal.time)
            binding.txtEndDate.text = selectedEndDate
        }, year, month, day)
        dialog.show()
    }

    private fun saveTask() {
        // ==================== Validation des champs obligatoires ====================
        val title = binding.inputTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.inputTitle.error = "Le titre est obligatoire"
            binding.inputTitle.requestFocus()
            return
        }
        binding.inputTitle.error = null

        val description = binding.inputDescription.text.toString().trim()
        val status = binding.spinnerStatus.selectedItem.toString()
        val creationDate = if (isEditMode) {
            // Préserve la date de création originale en mode édition
            repository.getTaskById(taskId)?.creationDate ?: currentDate()
        } else {
            currentDate()
        }

        if (isEditMode) {
            // ==================== Modification d'une tâche existante ====================
            val existing = repository.getTaskById(taskId) ?: return
            val updated = existing.copy(
                title = title,
                description = description,
                endDate = selectedEndDate,
                status = status
                // isCompleted et creationDate sont conservés
            )
            repository.updateTask(updated)
            Toast.makeText(this, "Tâche modifiée", Toast.LENGTH_SHORT).show()
        } else {
            // ==================== Création d'une nouvelle tâche ====================
            val newTask = Task(
                id = 0, // l'id sera assigné par le repository
                title = title,
                description = description,
                creationDate = creationDate,
                endDate = selectedEndDate,
                status = status,
                isCompleted = false
            )
            repository.addTask(newTask)
            Toast.makeText(this, "Tâche ajoutée", Toast.LENGTH_SHORT).show()
        }

        // Retour à la liste après enregistrement
        val intent = Intent(this, TaskListActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }

    private fun currentDate(): String {
        return java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(Date())
    }
}
