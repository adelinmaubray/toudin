package be.compuwave.toudin.dto.tasks

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class TaskModificationDto(val parentTask: Uuid? = null,
								   val listId: Uuid,
								   override val id: Uuid? = null,
							   override val dueDate: LocalDate? = null,
							   override val reminder: LocalDateTime? = null,
							   override val note: String? = null,
							   override val isImportant: Boolean,
							   override val isCompleted: Boolean) : TaskDto()
