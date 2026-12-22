package be.compuwave.toudin

import be.compuwave.toudin.database.DatabaseFactory
import be.compuwave.toudin.database.TasksListDao
import be.compuwave.toudin.database.TasksListTable
import be.compuwave.toudin.database.UserTable
import be.compuwave.toudin.dto.UserDto
import be.compuwave.toudin.dto.tasks.DetailsTaskDto
import be.compuwave.toudin.dto.tasks.TaskModificationDto
import be.compuwave.toudin.models.User
import be.compuwave.toudin.repositories.ListRepository
import be.compuwave.toudin.repositories.UserRepository
import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.slf4j.LoggerFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ToudinApplicationTest {
	@Test
	fun requestLoggingIncludesFinalStatusForMalformedTaskBody() = testApplication {
		val logger = LoggerFactory.getLogger("be.compuwave.toudin.plugins.RequestLogging") as Logger
		val appender = ListAppender<ILoggingEvent>().apply {
			context = logger.loggerContext
			start()
		}
		logger.addAppender(appender)

		try {
			application {
				module()
			}

			val response = client.post("/tasks") {
				contentType(ContentType.Application.Json)
				setBody(
					"""{"dueDate":"2026-12-12","isCompleted":false,"listId":"b6830458-3bd2-4e8f-b983-65b718c3cf75","isImportant":false}"""
				)
			}

			assertTrue(
				appender.list.any {
					it.level == Level.ERROR &&
						it.formattedMessage.startsWith("<- POST /tasks responds ${response.status}")
				},
				"Expected request log to include response status ${response.status}; logs were ${appender.list.map { it.formattedMessage }}",
			)
		} finally {
			logger.detachAppender(appender)
			appender.stop()
		}
	}

	@Test
	fun healthEndpointUsesKoinAndKotlinxSerialization() = testApplication {
		application {
			module()
		}

		val response = client.get("/health")

		assertEquals(HttpStatusCode.OK, response.status)
		assertEquals("""{"status":"UP"}""", response.bodyAsText())
	}

	@Test
	fun userRepositorySupportsCrudAndTaskListReferences() = testApplication {
		val database = DatabaseFactory.create()
		val repository = UserRepository(database)
		val user = User(
			id = null,
			name = "Doe",
			firstName = "Jane",
			email = "jane.doe@example.com",
			avatar = null,
		)

		val createdUser = requireNotNull(repository.create(user))
		val userId = requireNotNull(createdUser.id)
		assertEquals(user.copy(id = userId), createdUser)
		assertEquals(createdUser, repository.findById(userId))
		assertTrue(repository.findAll().contains(createdUser))

		val updatedUser = createdUser.copy(name = "Smith", avatar = "avatar.png")
		assertTrue(repository.update(updatedUser))
		assertEquals(updatedUser, repository.findById(userId))

		val listId = Uuid.random()
		suspendTransaction(db = database) {
			SchemaUtils.create(UserTable, TasksListTable)
			TasksListDao.newSuspend(listId) {
				this.userId = EntityID(userId, UserTable)
				iconId = null
				title = "Tasks"
				order = 0
			}
		}
		assertEquals(userId, ListRepository(database).findById(listId)?.userId)

		ListRepository(database).delete(listId)
		assertTrue(repository.delete(userId))
		assertNull(repository.findById(userId))
	}

	@Test
	fun taskCreationGeneratesMissingId() = testApplication {
		val database = DatabaseFactory.create()
		val listId = Uuid.random()
		val userId = Uuid.random()
		suspendTransaction(db = database) {
			SchemaUtils.create(UserTable, TasksListTable)
			UserTable.insert {
				it[UserTable.id] = EntityID(userId, UserTable)
				it[UserTable.name] = "Doe"
				it[UserTable.firstName] = "Jane"
				it[UserTable.email] = "jane.doe@example.com"
			}
			TasksListTable.insert {
				it[TasksListTable.id] = EntityID(listId, TasksListTable)
				it[TasksListTable.userId] = EntityID(userId, UserTable)
				it[TasksListTable.title] = "Tasks"
			}
		}

		application {
			module()
		}

		val created = client.post("/tasks") {
			contentType(ContentType.Application.Json)
			setBody(
				"""
					{"parentTask":null,"listId":"$listId","dueDate":"2026-12-20","reminder":null,"note":"Generated ID","isImportant":false,"isCompleted":false}
				""".trimIndent(),
			)
		}

		assertEquals(HttpStatusCode.Created, created.status)
		val createdJson = Json.parseToJsonElement(created.bodyAsText()).jsonObject
		val id = Uuid.parse(createdJson.getValue("id").jsonPrimitive.content)
		assertEquals("/tasks/$id", created.headers[HttpHeaders.Location])
	}

	@Test
	fun taskRoutesSupportCrud() = testApplication {
		val database = DatabaseFactory.create()
		val listId = Uuid.random()
		val id = Uuid.random()
		val subtaskId = Uuid.random()
		val userId = Uuid.random()
		suspendTransaction(db = database) {
			SchemaUtils.create(UserTable, TasksListTable)
			UserTable.insert {
				it[UserTable.id] = EntityID(userId, UserTable)
				it[UserTable.name] = "Doe"
				it[UserTable.firstName] = "Jane"
				it[UserTable.email] = "jane.doe@example.com"
			}
			TasksListTable.insert {
				it[TasksListTable.id] = EntityID(listId, TasksListTable)
				it[TasksListTable.userId] = EntityID(userId, UserTable)
				it[TasksListTable.title] = "Tasks"
			}
		}

		application {
			module()
		}

		assertEquals(HttpStatusCode.BadRequest, client.get("/tasks/not-a-uuid").status)
		val task = TaskModificationDto(
			parentTask = null,
			listId = listId,
			id = id,
			dueDate = LocalDate(2026, 12, 20),
			reminder = null,
			note = "Initial task",
			isImportant = true,
			isCompleted = false,
		)
		val encodedTask = Json.encodeToString(TaskModificationDto.serializer(), task)

		val created = client.post("/tasks") {
			contentType(ContentType.Application.Json)
			setBody(encodedTask)
		}

		assertEquals(HttpStatusCode.Created, created.status)
		assertEquals("/tasks/$id", created.headers[HttpHeaders.Location])
		assertEquals(task, Json.decodeFromString(TaskModificationDto.serializer(), created.bodyAsText()))

		val duplicate = client.post("/tasks") {
			contentType(ContentType.Application.Json)
			setBody(encodedTask)
		}
		assertEquals(HttpStatusCode.Conflict, duplicate.status)

		val subtask = task.copy(
			id = subtaskId,
			parentTask = id,
			note = "Nested task",
			isImportant = false,
		)
		val createdSubtask = client.post("/tasks") {
			contentType(ContentType.Application.Json)
			setBody(Json.encodeToString(TaskModificationDto.serializer(), subtask))
		}
		assertEquals(HttpStatusCode.Created, createdSubtask.status)

		val duplicateSubtask = client.post("/tasks") {
			contentType(ContentType.Application.Json)
			setBody(Json.encodeToString(TaskModificationDto.serializer(), subtask))
		}
		assertEquals(HttpStatusCode.Conflict, duplicateSubtask.status)

		val fetched = client.get("/tasks/$id")
		assertEquals(HttpStatusCode.OK, fetched.status)
		val fetchedTask = Json.decodeFromString(DetailsTaskDto.serializer(), fetched.bodyAsText())
		assertEquals(id, fetchedTask.id)
		assertEquals(listOf(subtaskId), fetchedTask.subtasks.map { it.id })

		val updatedTask = task.copy(note = "Updated task", isCompleted = true)
		val updated = client.put("/tasks/$id") {
			contentType(ContentType.Application.Json)
			setBody(Json.encodeToString(TaskModificationDto.serializer(), updatedTask))
		}
		assertEquals(HttpStatusCode.OK, updated.status)
		assertEquals(updatedTask, Json.decodeFromString(TaskModificationDto.serializer(), updated.bodyAsText()))
		val updatedDetails = Json.decodeFromString(
			DetailsTaskDto.serializer(),
			client.get("/tasks/$id").bodyAsText(),
		)
		assertEquals("Updated task", updatedDetails.note)

		val allTasks = client.get("/tasks")
		assertEquals(HttpStatusCode.OK, allTasks.status)
		assertEquals(true, allTasks.bodyAsText().contains("Updated task"))

		val deleted = client.delete("/tasks/$id")
		assertEquals(HttpStatusCode.NoContent, deleted.status)
		assertEquals(HttpStatusCode.NotFound, client.get("/tasks/$id").status)
		assertEquals(HttpStatusCode.NotFound, client.get("/tasks/$subtaskId").status)
	}

	@Test
	fun statusPagesHandlesExceptionsWithoutExposingInternalDetails() = testApplication {
		application {
			module()
			routing {
				get("/test-client-error") { throw IllegalArgumentException("invalid input") }
				get("/test-server-error") { throw IllegalStateException("internal details") }
			}
		}

		val clientError = client.get("/test-client-error")
		assertEquals(HttpStatusCode.BadRequest, clientError.status)

		val serverError = client.get("/test-server-error")
		assertEquals(HttpStatusCode.InternalServerError, serverError.status)
		assertEquals("", serverError.bodyAsText())
	}

	@Test
	fun kotlinSerializationHandlesSerializableModels() {
		val userDto = UserDto(
			id = Uuid.parse("00000000-0000-0000-0000-000000000005"),
			email = "user@example.com",
			firstName = "Test",
			lastName = "User",
			avatarUrl = null,
		)

		assertEquals(
			"""{"id":"00000000-0000-0000-0000-000000000005","email":"user@example.com","firstName":"Test","lastName":"User","avatarUrl":null}""",
			Json.encodeToString(UserDto.serializer(), userDto),
		)
	}
}
