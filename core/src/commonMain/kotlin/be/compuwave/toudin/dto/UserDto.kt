package be.compuwave.toudin.dto

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class UserDto(private val id: Uuid,
				   private val email: String,
				   private val firstName: String,
				   private val lastName: String,
				   private val avatarUrl: String?)
