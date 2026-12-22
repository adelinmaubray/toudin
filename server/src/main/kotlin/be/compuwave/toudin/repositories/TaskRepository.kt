package be.compuwave.toudin.repositories

import be.compuwave.toudin.database.ListTable
import be.compuwave.toudin.database.TaskEntity
import be.compuwave.toudin.database.TaskTable
import be.compuwave.toudin.models.Task
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import kotlin.uuid.Uuid

class TaskRepository(private val database: R2dbcDatabase) {
	private val initializationLock = Mutex()
	private var initialized = false
	
	suspend fun findAll(): List<Task> {
		ensureTable()
		return suspendTransaction(db = database) {
			TaskEntity.all().toList().map { it.toTaskEntity() }
		}
	}
	
	suspend fun findById(id: Uuid): Task? {
		ensureTable()
		return suspendTransaction(db = database) {
			TaskEntity.findById(id)?.toTaskEntity()
		}
	}
	
	suspend fun create(task: Task): Task? {
		ensureTable()
		return suspendTransaction(db = database) {
			val entity = task.id?.let { id ->
				if (TaskEntity.findById(id) != null) return@suspendTransaction null
				TaskEntity.newSuspend(id) { updateProperties(task) }
			} ?: TaskEntity.newSuspend { updateProperties(task) }
			entity.toTaskEntity()
		}
	}
	
	suspend fun update(task: Task): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = task.id?.let { TaskEntity.findById(it) } ?: return@suspendTransaction false
			record.updateProperties(task)
			true
		}
	}
	
	suspend fun delete(id: Uuid): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = TaskEntity.findById(id) ?: return@suspendTransaction false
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
					SchemaUtils.create(ListTable, TaskTable)
				}
				initialized = true
			}
		} finally {
			initializationLock.unlock()
		}
	}
	
	private fun TaskEntity.updateProperties(task: Task) {
		parentTask = task.parentTask?.let { EntityID(it, TaskTable) }
		listId = EntityID(task.listId, ListTable)
		dueDate = task.dueDate
		reminder = task.reminder
		note = task.note
		isImportant = task.isImportant
		isCompleted = task.isCompleted
	}
	
	private fun TaskEntity.toTaskEntity(): Task = Task(
		id = id.value,
		parentTask = parentTask?.value,
		listId = listId.value,
		dueDate = dueDate,
		reminder = reminder,
		note = note,
		isImportant = isImportant,
		isCompleted = isCompleted,
	)
	
	private suspend fun TaskEntity.deleteSubtree() {
		TaskEntity.find { TaskTable.parentTask eq id }.toList().forEach { it.deleteSubtree() }
		delete()
	}
}
