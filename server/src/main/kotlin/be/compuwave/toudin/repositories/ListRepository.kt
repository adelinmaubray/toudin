package be.compuwave.toudin.repositories

import be.compuwave.toudin.database.TasksListDao
import be.compuwave.toudin.database.TasksListTable
import be.compuwave.toudin.database.UserTable
import be.compuwave.toudin.models.TasksList
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class ListRepository(private val database: R2dbcDatabase) {
	suspend fun findById(id: Uuid): TasksList? {
		return suspendTransaction(db = database) {
			SchemaUtils.create(UserTable, TasksListTable)
			TasksListDao.findById(id)?.toListEntity()
		}
	}

	suspend fun delete(id: Uuid) {
		return suspendTransaction(db = database) {
			TasksListDao.findById(id)?.delete()
		}
	}

}

internal fun TasksListDao.toListEntity(): TasksList = TasksList(
	id = id.value,
	userId = userId.value,
	iconId = iconId,
	title = title,
	order = order,
)
