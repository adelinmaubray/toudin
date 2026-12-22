package be.compuwave.toudin.database

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.r2dbc.ExperimentalR2dbcDaoApi
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntity
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntityClass
import kotlin.uuid.Uuid

object TasksListTable : UuidTable("list") {
	val userId = reference("user_id", UserTable)
	val iconId = varchar("icon", 255).nullable()
	val title = varchar("title", 255)
//	val background = varchar("background", 255).nullable()
	val order = integer("order").default(0)
}

@OptIn(ExperimentalR2dbcDaoApi::class)
class TasksListDao(id: EntityID<Uuid>) : UuidEntity(id) {
	
	companion object : UuidEntityClass<TasksListDao>(TasksListTable)
	
	var userId by TasksListTable.userId
	var iconId by TasksListTable.iconId
	var title by TasksListTable.title
	var order by TasksListTable.order
}
