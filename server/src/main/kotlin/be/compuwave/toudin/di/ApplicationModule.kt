package be.compuwave.toudin.di

import be.compuwave.toudin.database.DatabaseFactory
import be.compuwave.toudin.facades.TaskFacade
import be.compuwave.toudin.mappers.TaskMapper
import be.compuwave.toudin.mappers.TaskMapperImpl
import be.compuwave.toudin.repositories.TaskRepository
import be.compuwave.toudin.services.HealthService
import be.compuwave.toudin.services.TaskService
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration
import org.koin.dsl.module

val applicationModule = module {
	KotlinLoggingConfiguration.logStartupMessage = false
	single { HealthService() }
	single { DatabaseFactory.create() }
	single<TaskRepository> { TaskRepository(get()) }
	single { TaskService(get()) }
	single<TaskMapper> { TaskMapperImpl() }
	single { TaskFacade(get(), get()) }
}
