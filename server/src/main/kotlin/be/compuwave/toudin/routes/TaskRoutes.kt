package be.compuwave.toudin.routes

import be.compuwave.toudin.dto.tasks.TaskModificationDto
import be.compuwave.toudin.facades.TaskFacade
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.taskRoutes(taskFacade: TaskFacade) {
	route("/tasks") {
		
		// TODO add endpoint to get MyDay list
		// TODO add endpoint to get important list
		
		get {
			call.respond(taskFacade.findAll()) // TODO should get for one list
		}
		
		get("/{id}") {
			call.respond(taskFacade.findById(call.parameters["id"]))
		}
		
		post {
			val task = taskFacade.create(call.receive<TaskModificationDto>())
			call.response.headers.append(HttpHeaders.Location, "/tasks/${task.id}")
			call.respond(HttpStatusCode.Created, task)
		}
		
		put("/{id}") {
			call.respond(taskFacade.update(call.parameters["id"], call.receive<TaskModificationDto>()))
		}
		
		delete("/{id}") {
			taskFacade.delete(call.parameters["id"])
			call.respond(HttpStatusCode.NoContent)
		}
	}
}
