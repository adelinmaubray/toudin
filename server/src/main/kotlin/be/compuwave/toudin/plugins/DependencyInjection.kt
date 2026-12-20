package be.compuwave.toudin.plugins

import be.compuwave.toudin.di.applicationModule
import io.ktor.server.application.*
import org.koin.ktor.plugin.Koin

fun Application.configureDependencyInjection() {
	install(Koin) {
		modules(applicationModule)
	}
}
