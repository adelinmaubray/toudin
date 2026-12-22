package be.compuwave.toudin.services

import be.compuwave.toudin.exceptions.TaskConflictException
import be.compuwave.toudin.exceptions.TaskNotFoundException
import be.compuwave.toudin.models.Task
import be.compuwave.toudin.repositories.TaskRepository
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class TaskService(private val taskRepository: TaskRepository) {
	suspend fun findAll(): List<Task> = taskRepository.findAll()

	suspend fun findById(id: Uuid): Task? = taskRepository.findById(id)

	suspend fun create(task: Task): Task {
		if (task.parentTask?.let { taskRepository.findById(it) == null } == true) throw TaskConflictException()
		return taskRepository.create(task) ?: throw TaskConflictException()
	}

	suspend fun update(task: Task): Task {
		val id = task.id ?: throw IllegalArgumentException("Task id is required")
		if (taskRepository.findById(id) == null) throw TaskNotFoundException(id)

		val tasksById = taskRepository.findAll().associateBy { it.id }
		var parentId = task.parentTask
		val visitedParents = mutableSetOf<Uuid>()
		while (parentId != null) {
			if (parentId == id || !visitedParents.add(parentId)) throw TaskConflictException()
			val parent = tasksById[parentId] ?: throw TaskConflictException()
			parentId = parent.parentTask
		}

		if (!taskRepository.update(task)) throw TaskNotFoundException(id)
		return task
	}

	suspend fun delete(id: Uuid) {
		if (!taskRepository.delete(id)) throw TaskNotFoundException(id)
	}
}
