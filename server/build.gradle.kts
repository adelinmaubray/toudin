plugins {
	alias(libs.plugins.kotlinJvm)
	alias(libs.plugins.kotlinSerialization)
	application
}

group = "be.compuwave.toudin"
version = "1.0.0"

application {
	mainClass.set("be.compuwave.toudin.ToudinApplicationKt")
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
	implementation(libs.ktor.serialization.kotlinx.json)
	implementation(libs.koin.ktor)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.kotlinLogging)
	implementation(libs.logback)
	testImplementation(libs.ktor.server.test.host)
	testImplementation(libs.kotlin.test.junit5)
}

tasks.test {
	useJUnitPlatform()
}
