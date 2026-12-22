package be.compuwave.toudin.services

import be.compuwave.toudin.models.HealthResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.koin.core.annotation.Singleton

@Singleton
class HealthService {
	private val logger = KotlinLogging.logger {}

	fun health() = HealthResponse(status = "UP")
		.also { logger.info { "Health check: ${it.status}" } }
}
