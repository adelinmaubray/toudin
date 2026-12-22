package be.compuwave.toudin.database

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.r2dbc.ExperimentalR2dbcDaoApi
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntity
import org.jetbrains.exposed.v1.dao.r2dbc.UuidEntityClass
import kotlin.uuid.Uuid

object UserTable : UuidTable("users") {
	val name = varchar("name", 255)
	val firstName = varchar("first_name", 255)
	val email = varchar("email", 255)
	val avatar = varchar("avatar", 255).nullable()
}

@OptIn(ExperimentalR2dbcDaoApi::class)
class UserDao(id: EntityID<Uuid>) : UuidEntity(id) {
	companion object : UuidEntityClass<UserDao>(UserTable)

	var name by UserTable.name
	var firstName by UserTable.firstName
	var email by UserTable.email
	var avatar by UserTable.avatar
}