package be.compuwave.toudin

import be.compuwave.toudin.plugins.configureDependencyInjection
import be.compuwave.toudin.plugins.configureRouting
import be.compuwave.toudin.plugins.configureSerialization
import io.ktor.server.application.*

fun Application.module() {
	configureDependencyInjection()
	configureSerialization()
	configureRouting()
}
