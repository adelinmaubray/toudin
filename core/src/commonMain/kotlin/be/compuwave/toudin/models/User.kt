package be.compuwave.toudin.models

data class User(private val id: Long,
				private val email: String,
				private val firstName: String,
				private val lastName: String,
				private val avatarUrl: String?)
