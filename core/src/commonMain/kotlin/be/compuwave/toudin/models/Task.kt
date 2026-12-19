package be.compuwave.toudin.models

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Task(private val id: Long,
				private val subtasks: kotlin.collections.List<Task>,
				private val dueDate: LocalDateTime?,
				private val reminder: LocalDateTime?,
				private val note: String?,
				private val isImportant: Boolean,
				private val isCompleted: Boolean)
