package be.compuwave.toudin.models

import kotlin.uuid.Uuid

data class User(
	val id: Uuid?,
	val name: String,
	val firstName: String,
	val email: String,
	val avatar: String?,
)