plugins {
	alias(libs.plugins.kotlinJvm)
	alias(libs.plugins.kotlinSpring)
	alias(libs.plugins.springBoot)
	alias(libs.plugins.springDependencyManagement)
}

group = "be.compuwave.toudin"
version = "1.0.0"
springBoot {
	mainClass.set("be.compuwave.toudin.ToudinApplicationKt")
}

tasks.processResources {
	val applicationProperties = mapOf(
		"applicationTitle" to rootProject.name,
		"applicationVersion" to project.version.toString()
	)
	inputs.properties(applicationProperties)
	filesMatching("config/application.yml") {
		expand(applicationProperties)
	}
}

dependencies {
	api(project(":core"))
	// Kotlin
	implementation(libs.spring.boot.kotlinx.serialization.json)
	implementation(libs.kotlinx.serialization.json)
	
	// Spring
	implementation(libs.spring.boot.starter.web)
	implementation(libs.spring.boot.starter.actuator)
	developmentOnly(libs.spring.boot.devtools)
	testImplementation(libs.spring.boot.starter.test)
}

tasks.test {
	useJUnitPlatform()
}
