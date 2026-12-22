plugins {
	alias(libs.plugins.kotlinJvm)
	alias(libs.plugins.kotlinSerialization)
	alias(libs.plugins.ksp)
	alias(libs.plugins.koinCompiler)
	application
}

group = "be.compuwave.toudin"
version = "1.0.0"

application {
	mainClass.set("be.compuwave.toudin.ApplicationKt")
	applicationDefaultJvmArgs = listOf(
		"--enable-native-access=ALL-UNNAMED",
		"-Dtoudin.version=${project.version}",
		"-Dktor.version=${libs.versions.ktor.get()}"
	)
}

dependencies {
	api(project(":core"))
	implementation(libs.ktor.server.core)
	implementation(libs.ktor.server.netty)
	implementation(libs.ktor.server.content.negotiation)
	implementation(libs.ktor.server.status.pages)
	implementation(libs.ktor.serialization.kotlinx.json)
	implementation(platform(libs.koin.bom))
	implementation(libs.koin.annotations)
	implementation(libs.koin.ktor)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.kotlinLogging)
	implementation(libs.logback)
	implementation(libs.kmapper.annotations)
	implementation(libs.exposed.core)
	implementation(libs.exposed.r2dbc)
	implementation(libs.exposed.dao.r2dbc)
	implementation(libs.exposed.kotlin.datetime)
	implementation(libs.r2dbc.postgresql)
	implementation(libs.r2dbc.h2)
	ksp(libs.kmapper.processor)
	testImplementation(libs.ktor.server.test.host)
	testImplementation(libs.kotlin.test.junit5)
}

tasks.test {
	useJUnitPlatform()
}
