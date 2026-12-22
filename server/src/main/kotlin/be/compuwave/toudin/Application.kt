package be.compuwave.toudin

import be.compuwave.toudin.plugins.*
import io.ktor.server.application.*
import io.ktor.server.netty.*

fun Application.module() {
	configureDependencyInjection()
	configureRequestLogging()
	configureSerialization()
	configureStatusPages()
	configureRouting()
}

fun main(args: Array<String>) {
	println(
		"""  _______          _____  _
 |__   __|        |  __ \(_)
    | | ___  _   _| |  | |_ _ __
    | |/ _ \| | | | |  | | | '_ \
    | | (_) | |_| | |__| | | | | |
    |_|\___/ \__,_|_____/|_|_| |_|""".trimEnd()
	)
	println()
	println("  Project version: ${System.getProperty("toudin.version", "unknown")}")
	println("  Ktor version: ${System.getProperty("ktor.version", "unknown")}")
	println()

	EngineMain.main(args)
}
