package be.compuwave.toudin.plugins

import be.compuwave.toudin.exceptions.TaskConflictException
import be.compuwave.toudin.exceptions.TaskNotFoundException
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import kotlinx.coroutines.CancellationException

private val logger = KotlinLogging.logger {}

fun Application.configureStatusPages() {
	install(StatusPages) {
		exception<TaskNotFoundException> { call, cause ->
			logger.error(cause) { "Task not found" }
			call.respond(HttpStatusCode.NotFound, cause.message ?: "Task not found")
		}
		exception<TaskConflictException> { call, cause ->
			logger.error(cause) { "Task conflict" }
			call.respond(HttpStatusCode.Conflict)
		}
		exception<IllegalArgumentException> { call, cause ->
			logger.error(cause) { "Invalid request" }
			call.respond(HttpStatusCode.BadRequest)
		}
		exception<Exception> { call, cause ->
			if (cause is CancellationException) throw cause
			logger.error(cause) { "Internal server error" }
			call.respond(HttpStatusCode.InternalServerError)
		}
	}
}
