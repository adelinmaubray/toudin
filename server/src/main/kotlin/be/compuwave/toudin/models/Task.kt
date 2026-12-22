package be.compuwave.toudin.models

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.Uuid

data class Task(
	val id: Uuid?,
	val parentTask: Uuid?,
	val tasksList: TasksList,
	val dueDate: LocalDate?,
	val reminder: LocalDateTime?,
	val note: String?,
	val isImportant: Boolean,
	val isCompleted: Boolean,
)
