package be.compuwave.toudin.di

import be.compuwave.toudin.services.HealthService
import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration
import org.koin.dsl.module

val applicationModule = module {
	KotlinLoggingConfiguration.logStartupMessage = false
	single<KLogger> { KotlinLogging.logger(HealthService::class.java.name) }
	single { HealthService(get()) }
}