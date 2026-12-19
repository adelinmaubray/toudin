package be.compuwave.toudin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
class ToudinApplication

fun main(args: Array<String>) {
	runApplication<ToudinApplication>(*args)
}

@RestController
class GreetingController {
	@GetMapping("/")
	fun greeting(): String = sayHello("Spring Boot")
}
