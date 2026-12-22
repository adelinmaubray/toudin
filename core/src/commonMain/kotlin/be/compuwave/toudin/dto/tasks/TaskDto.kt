package be.compuwave.toudin.dto.tasks

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
abstract class TaskDto {
	abstract val id: Uuid?
	abstract val dueDate: LocalDate?
	abstract val reminder: LocalDateTime?
	abstract val note: String?
	abstract val isImportant: Boolean
	abstract val isCompleted: Boolean
}
