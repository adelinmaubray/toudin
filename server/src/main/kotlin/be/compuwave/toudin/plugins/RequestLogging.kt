package be.compuwave.toudin.plugins

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.server.application.*
import io.ktor.server.application.hooks.*
import io.ktor.server.request.*
import io.ktor.util.*

private val logger = KotlinLogging.logger {}
private val requestStartTime = AttributeKey<Long>("RequestStartTime")

private fun logRequestDuration(call: ApplicationCall) {
	val startTime = call.attributes.getOrNull(requestStartTime) ?: return
	call.attributes.remove(requestStartTime)
	val elapsedMilliseconds = (System.nanoTime() - startTime) / 1_000_000.0
	val status = call.response.status()
	val message = "<- ${call.request.httpMethod} ${call.request.path()} responds $status in ${elapsedMilliseconds}ms"

	if (status == null || status.value !in 200..299) {
		logger.error { message }
	} else {
		logger.info { message }
	}
}

fun Application.configureRequestLogging() {
	val requestLoggingPlugin = createApplicationPlugin("RequestLogging") {
		onCall { call ->
			call.attributes.put(requestStartTime, System.nanoTime())
			logger.info { "-> ${call.request.httpMethod} ${call.request.path()}" }
		}

		on(ResponseSent) { call ->
			logRequestDuration(call)
		}
	}

	install(requestLoggingPlugin)
}
