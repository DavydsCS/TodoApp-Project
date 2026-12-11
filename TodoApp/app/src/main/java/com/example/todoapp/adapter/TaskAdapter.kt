package com.example.todoapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.R
import com.example.todoapp.databinding.ItemTaskBinding
import com.example.todoapp.model.Task
import com.example.todoapp.repository.TaskRepository

/**
 * Adapter de la liste des tâches pour le RecyclerView.
 *
 * Rôle :
 * - Lie chaque objet [Task] à une ligne XML (item_task.xml).
 * - Gère les interactions utilisateur sur chaque ligne :
 *     * clic sur la Checkbox -> modification du statut (complété / non complété)
 *     * clic sur le bouton supprimer -> suppression de la tâche
 *     * clic sur la ligne -> ouverture des détails de la tâche
 *
 * L'adapter délègue toutes les modifications de données au [TaskRepository]
 * et informe l'activité appelante via des callbacks afin qu'elle puisse
 * rafraîchir l'affichage.
 */
class TaskAdapter(
    private val tasks: List<Task>,
    private val repository: TaskRepository,
    private val onTaskClick: (Task) -> Unit,
    private val onStatusChanged: (Task) -> Unit,
    private val onDeleteClicked: (Long) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task, repository: TaskRepository,
                 onTaskClick: (Task) -> Unit,
                 onStatusChanged: (Task) -> Unit,
                 onDeleteClicked: (Long) -> Unit) {
            binding.taskTitle.text = task.title
            binding.taskDate.text = if (task.endDate.isNotEmpty()) task.endDate else task.creationDate

            // Checkbox : reflète le statut de complétion
            binding.taskCheckbox.isChecked = task.isCompleted
            binding.taskCheckbox.setOnCheckedChangeListener(null) // évite les appels parasites lors du bind
            binding.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
                // Flux de mise à jour du statut (étape 2-8, voir documentation)
                repository.updateTaskStatus(task.id, isChecked)
                onStatusChanged(task.copy(isCompleted = isChecked))
            }

            // Style visuel si terminée (barré + texte grisé)
            if (task.isCompleted) {
                binding.taskTitle.paintFlags = binding.taskTitle.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                binding.taskTitle.setTextColor(android.graphics.Color.parseColor("#9E9E9E"))
                binding.taskDate.setTextColor(android.graphics.Color.parseColor("#9E9E9E"))
            } else {
                binding.taskTitle.paintFlags = binding.taskTitle.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.taskTitle.setTextColor(android.graphics.Color.parseColor("#212121"))
                binding.taskDate.setTextColor(android.graphics.Color.parseColor("#757575"))
            }

            // Clic sur la ligne -> ouvre les détails
            binding.root.setOnClickListener { onTaskClick(task) }

            // Clic sur la corbeille -> supprime la tâche
            binding.btnDelete.setOnClickListener { onDeleteClicked(task.id) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task, repository, onTaskClick, onStatusChanged, onDeleteClicked)
    }

    override fun getItemCount(): Int = tasks.size

    /** Met à jour la liste des tâches affichées et rafraîchit le RecyclerView. */
    fun submitList(_newTasks: List<Task>) {
        // L'activité recrée l'adapter à chaque chargement (approche simple et lisible).
        // Cette méthode est conservée pour cohérence d'API.
    }
}
