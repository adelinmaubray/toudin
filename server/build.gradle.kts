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

dependencies {
	api(project(":core"))
	// Kotlin
	implementation(libs.spring.boot.kotlinx.serialization.json)
	implementation(libs.kotlinx.serialization.json)
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	
	// Spring
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.test {
	useJUnitPlatform()
}
