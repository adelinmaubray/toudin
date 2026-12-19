package be.compuwave.toudin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ToudinApplication

fun main(args: Array<String>) {
	runApplication<ToudinApplication>(*args)
}
