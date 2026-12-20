package be.compuwave.toudin

import io.ktor.server.netty.*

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
