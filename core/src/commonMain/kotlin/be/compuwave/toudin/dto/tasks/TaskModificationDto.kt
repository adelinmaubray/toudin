package be.compuwave.toudin.dto.tasks

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class TaskModificationDto(val parentTask: Uuid?,
								   val listId: Uuid,
								   override val id: Uuid? = null,
							   override val dueDate: LocalDate?,
							   override val reminder: LocalDateTime?,
							   override val note: String?,
							   override val isImportant: Boolean,
							   override val isCompleted: Boolean) : TaskDto()
