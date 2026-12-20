package be.compuwave.toudin.plugins

import be.compuwave.toudin.routes.healthRoutes
import be.compuwave.toudin.services.HealthService
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
	val healthService by inject<HealthService>()
	routing {
		healthRoutes(healthService)
	}
}
