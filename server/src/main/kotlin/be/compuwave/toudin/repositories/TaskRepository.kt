package be.compuwave.toudin.repositories

import be.compuwave.toudin.database.*
import be.compuwave.toudin.models.Task
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class TaskRepository(private val database: R2dbcDatabase) {
	private val initializationLock = Mutex()
	private var initialized = false
	
	suspend fun findAll(): List<Task> {
		ensureTable()
		return suspendTransaction(db = database) {
			TaskDao.all().toList().map { it.toTaskEntity() }
		}
	}
	
	suspend fun findById(id: Uuid): Task? {
		ensureTable()
		return suspendTransaction(db = database) {
			TaskDao.findById(id)?.toTaskEntity()
		}
	}
	
	suspend fun create(task: Task): Task? {
		ensureTable()
		return suspendTransaction(db = database) {
			val entity = task.id?.let { id ->
				if (TaskDao.findById(id) != null) return@suspendTransaction null
				TaskDao.newSuspend(id) { updateProperties(task) }
			} ?: TaskDao.newSuspend { updateProperties(task) }
			entity.toTaskEntity()
		}
	}
	
	suspend fun update(task: Task): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = task.id?.let { TaskDao.findById(it) } ?: return@suspendTransaction false
			record.updateProperties(task)
			true
		}
	}
	
	suspend fun delete(id: Uuid): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = TaskDao.findById(id) ?: return@suspendTransaction false
			record.deleteSubtree()
			true
		}
	}
	
	private suspend fun ensureTable() {
		if (initialized) return
		initializationLock.lock()
		try {
			if (!initialized) {
				suspendTransaction(db = database) {
					SchemaUtils.create(UserTable, TasksListTable, TaskTable)
				}
				initialized = true
			}
		} finally {
			initializationLock.unlock()
		}
	}
	
	private fun TaskDao.updateProperties(task: Task) {
		parentTask = task.parentTask?.let { EntityID(it, TaskTable) }
		listId = EntityID(requireNotNull(task.tasksList.id) { "Task list id is required" }, TasksListTable)
		dueDate = task.dueDate
		reminder = task.reminder
		note = task.note
		isImportant = task.isImportant
		isCompleted = task.isCompleted
	}
	
	private suspend fun TaskDao.toTaskEntity(): Task {
		val tasksList = TasksListDao.findById(listId.value)?.toListEntity()
			?: error("Task list ${listId.value} not found")
		return Task(
			id = id.value,
			parentTask = parentTask?.value,
			tasksList = tasksList,
			dueDate = dueDate,
			reminder = reminder,
			note = note,
			isImportant = isImportant,
			isCompleted = isCompleted,
		)
	}
	
	private suspend fun TaskDao.deleteSubtree() {
		TaskDao.find { TaskTable.parentTask eq id }.toList().forEach { it.deleteSubtree() }
		delete()
	}
}
