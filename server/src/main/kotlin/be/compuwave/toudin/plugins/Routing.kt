package be.compuwave.toudin.plugins

import be.compuwave.toudin.facades.TaskFacade
import be.compuwave.toudin.routes.healthRoutes
import be.compuwave.toudin.routes.taskRoutes
import be.compuwave.toudin.services.HealthService
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
	val healthService by inject<HealthService>()
	val taskFacade by inject<TaskFacade>()
	routing {
		healthRoutes(healthService)
		taskRoutes(taskFacade)
	}
}
