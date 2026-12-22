package be.compuwave.toudin.mappers

import be.compuwave.toudin.dto.tasks.DetailsTaskDto
import be.compuwave.toudin.dto.tasks.TaskModificationDto
import be.compuwave.toudin.models.Task
import be.compuwave.toudin.models.TasksList
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class TaskMapper {
	fun toEntity(taskModificationDto: TaskModificationDto, tasksList: TasksList): Task = Task(
		id = taskModificationDto.id,
		parentTask = taskModificationDto.parentTask,
		tasksList = tasksList,
		dueDate = taskModificationDto.dueDate,
		reminder = taskModificationDto.reminder,
		note = taskModificationDto.note,
		isImportant = taskModificationDto.isImportant,
		isCompleted = taskModificationDto.isCompleted,
	)

	fun toModificationDto(task: Task): TaskModificationDto = TaskModificationDto(
		parentTask = task.parentTask,
		listId = requireNotNull(task.tasksList.id) { "Task list id is required" },
		id = task.id,
		dueDate = task.dueDate,
		reminder = task.reminder,
		note = task.note,
		isImportant = task.isImportant,
		isCompleted = task.isCompleted,
	)

	fun toDto(taskEntities: List<Task>): List<DetailsTaskDto> {
		val subtasksByParentId = taskEntities.groupBy { it.parentTask }
		return taskEntities.filter { it.parentTask == null }.map { toDto(it, subtasksByParentId) }
	}

	fun toDto(task: Task, taskEntities: List<Task>): DetailsTaskDto =
		toDto(task, taskEntities.groupBy { it.parentTask })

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
