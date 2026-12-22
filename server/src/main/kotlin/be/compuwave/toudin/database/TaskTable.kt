package be.compuwave.toudin.database

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.r2dbc.ExperimentalR2dbcDaoApi
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntity
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntityClass
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.datetime
import kotlin.uuid.Uuid

object TaskTable : UuidTable("task") {
	val parentTask = reference("parent_task", this).nullable()
	val listId = reference("list_id", ListTable)
	val dueDate = date("due_date").nullable()
	val reminder = datetime("reminder").nullable()
	val note = text("note").nullable()
	val isImportant = bool("is_important")
	val isCompleted = bool("is_completed")
}

@OptIn(ExperimentalR2dbcDaoApi::class)
class TaskEntity(id: EntityID<Uuid>) : UuidEntity(id) {
	companion object : UuidEntityClass<TaskEntity>(TaskTable)
	
	var parentTask by TaskTable.parentTask
	var listId by TaskTable.listId
	var dueDate by TaskTable.dueDate
	var reminder by TaskTable.reminder
	var note by TaskTable.note
	var isImportant by TaskTable.isImportant
	var isCompleted by TaskTable.isCompleted
}
