package be.compuwave.toudin.database

import org.jetbrains.exposed.v1.core.dao.id.UuidTable

object ListTable : UuidTable("list") {
	val userId = long("user_id")
}
