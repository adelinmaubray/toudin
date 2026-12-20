package be.compuwave.toudin.services

import be.compuwave.toudin.models.HealthResponse
import io.github.oshai.kotlinlogging.KLogger

class HealthService(private val logger: KLogger) {
	fun health() = HealthResponse(status = "UP")
		.also { logger.info { "Health check: ${it.status}" } }
}
