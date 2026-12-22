package be.compuwave.toudin.models

import kotlin.uuid.Uuid

data class TasksList(
	val id: Uuid?,
	val userId: Uuid,
	val iconId: String?,
	val title: String,
	val order: Int
)
