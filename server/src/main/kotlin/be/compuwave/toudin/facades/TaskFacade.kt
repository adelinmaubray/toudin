package be.compuwave.toudin.facades

import be.compuwave.toudin.dto.tasks.DetailsTaskDto
import be.compuwave.toudin.dto.tasks.TaskModificationDto
import be.compuwave.toudin.exceptions.TaskNotFoundException
import be.compuwave.toudin.mappers.TaskMapper
import be.compuwave.toudin.services.TaskService
import kotlin.uuid.Uuid

class TaskFacade(
	private val taskService: TaskService,
	private val taskMapper: TaskMapper,
) {
	suspend fun findAll() = taskMapper.toDto(taskService.findAll())
	
	suspend fun findById(id: String?): DetailsTaskDto {
		val taskId = id.toUuid()
		val task = taskService.findById(taskId) ?: throw TaskNotFoundException(id ?: "")
		TODO("Get subtasks")
	}
	
	suspend fun create(task: TaskModificationDto): TaskModificationDto {
		val entity = taskService.create(taskMapper.toEntity(task))
		return taskMapper.toModificationDto(entity)
	}
	
	suspend fun update(id: String?, task: TaskModificationDto): TaskModificationDto {
		val taskId = id.toUuid()
		val entity = taskMapper.toEntity(task)
		if (entity.id != taskId) throw IllegalArgumentException("Task id does not match path id")
		return taskMapper.toModificationDto(taskService.update(entity))
	}
	
	suspend fun delete(id: String?) = taskService.delete(id.toUuid())
	
	private fun String?.toUuid(): Uuid = this?.let {
		try {
			Uuid.parse(it)
		} catch (_: IllegalArgumentException) {
			throw IllegalArgumentException("Invalid task id")
		}
	} ?: throw IllegalArgumentException("Task id is required")
}
