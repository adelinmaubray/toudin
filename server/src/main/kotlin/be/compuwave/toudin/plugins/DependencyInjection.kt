package be.compuwave.toudin.plugins

import be.compuwave.toudin.database.DatabaseFactory
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration
import io.ktor.server.application.*
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.koin.core.annotation.*
import org.koin.ktor.plugin.Koin
import org.koin.plugin.module.dsl.withConfiguration

@Module
@ComponentScan("be.compuwave.toudin.repositories")
class RepositoryModule

@Module
@ComponentScan("be.compuwave.toudin.services")
class ServiceModule

@Module
@ComponentScan("be.compuwave.toudin.mappers")
class MapperModule

@Module
@ComponentScan("be.compuwave.toudin.facades")
class FacadeModule

@Module(includes = [RepositoryModule::class, ServiceModule::class, MapperModule::class, FacadeModule::class])
@Configuration
@ComponentScan("be.compuwave.toudin.plugins")
class ApplicationModule {
	@Singleton
	fun database(): R2dbcDatabase = DatabaseFactory.create()
}

@KoinApplication
object ToudinKoinApplication

fun Application.configureDependencyInjection() {
	KotlinLoggingConfiguration.logStartupMessage = false
	install(Koin) {
		withConfiguration<ToudinKoinApplication>()
	}
}
