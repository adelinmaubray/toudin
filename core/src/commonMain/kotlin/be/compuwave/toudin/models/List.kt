package be.compuwave.toudin.models

data class List(private val id: Long,
				private val title: String,
				private val icon: String?,
				private val order: Int,
				private val backgroundUrl: String?)
