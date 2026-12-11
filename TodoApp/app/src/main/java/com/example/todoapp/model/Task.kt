package com.example.todoapp.model

/**
 * Modèle représentant une tâche de l'application Todo App.
 *
 * Cette classe est une simple entité de données (POJO/POKO) qui contient
 * toutes les informations nécessaires pour décrire une tâche :
 * - un identifiant unique
 * - un titre
 * - une description
 * - une date de création
 * - une date de fin (échéance)
 * - un statut (À faire / En cours / Terminée)
 * - un indicateur de complétion (coché / non coché)
 *
 * Aucun lien avec Android (ni Context, ni View) n'est présent ici afin de
 * garder le modèle totalement indépendant de l'interface.
 */
data class Task(
    /** Identifiant unique de la tâche (généré par le repository). */
    val id: Long,
    /** Titre de la tâche (obligatoire). */
    val title: String,
    /** Description détaillée de la tâche (optionnelle). */
    val description: String = "",
    /** Date de création au format "dd/MM/yyyy". */
    val creationDate: String = "",
    /** Date de fin / échéance au format "dd/MM/yyyy" (optionnelle). */
    val endDate: String = "",
    /** Statut de la tâche parmi : "À faire", "En cours", "Terminée". */
    val status: String = "À faire",
    /** Indique si la tâche est marquée comme terminée (checkbox). */
    val isCompleted: Boolean = false
) {
    /**
     * Retourne une copie de cette tâche avec le statut de complétion inversé.
     * Utilisé lors du clic sur la Checkbox.
     */
    fun toggleCompleted(): Task = copy(isCompleted = !isCompleted)

    /**
     * Retourne une version lisible de la tâche pour l'affichage dans la liste.
     */
    fun displaySummary(): String {
        val datePart = if (endDate.isNotEmpty()) endDate else creationDate
        return if (datePart.isNotEmpty()) "$title  •  $datePart" else title
    }
}
