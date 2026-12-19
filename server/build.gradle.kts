plugins {
	alias(libs.plugins.kotlinJvm)
	alias(libs.plugins.kotlinSpring)
	alias(libs.plugins.springBoot)
	alias(libs.plugins.springDependencyManagement)
}

group = "be.compuwave.toudin"
version = "1.0.0"
springBoot {
	mainClass.set("be.compuwave.toudin.ApplicationKt")
}

dependencies {
	api(project(":core"))
	implementation("org.springframework.boot:spring-boot-starter-web")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.test {
	useJUnitPlatform()
}
