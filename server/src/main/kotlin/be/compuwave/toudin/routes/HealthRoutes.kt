package be.compuwave.toudin.routes

import be.compuwave.toudin.services.HealthService
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.healthRoutes(healthService: HealthService) {
	get("/health") {
		call.respond(healthService.health())
	}
}
