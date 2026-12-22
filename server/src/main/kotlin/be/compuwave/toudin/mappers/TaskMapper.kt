package be.compuwave.toudin.mappers

import be.compuwave.toudin.dto.tasks.DetailsTaskDto
import be.compuwave.toudin.dto.tasks.TaskModificationDto
import be.compuwave.toudin.models.Task
import com.syouth.kmapper.processor_annotations.Mapper
import kotlin.uuid.Uuid

@Mapper
interface TaskMapper {
	fun toEntity(taskModificationDto: TaskModificationDto): Task

	fun toModificationDto(task: Task): TaskModificationDto

	fun toDto(taskEntities: List<Task>): List<DetailsTaskDto> {
		val subtasksByParentId = taskEntities.groupBy { it.parentTask }
		return taskEntities.filter { it.parentTask == null }.map { toDto(it, subtasksByParentId) }
	}

	private fun toDto(task: Task, subtasksByParentId: Map<Uuid?, List<Task>>): DetailsTaskDto =
		DetailsTaskDto(
			subtasks = subtasksByParentId[task.id].orEmpty().map { toDto(it, subtasksByParentId) },
			id = task.id,
			dueDate = task.dueDate,
			reminder = task.reminder,
			note = task.note,
			isImportant = task.isImportant,
			isCompleted = task.isCompleted,
		)
}
