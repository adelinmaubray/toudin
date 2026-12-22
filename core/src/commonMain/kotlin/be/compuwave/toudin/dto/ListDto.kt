package be.compuwave.toudin.dto

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class ListDto(private val id: Uuid,
				   private val title: String,
				   private val icon: String?,
				   private val order: Int,
				   private val backgroundUrl: String?)
