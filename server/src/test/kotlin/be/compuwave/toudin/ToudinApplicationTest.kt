package be.compuwave.toudin

import be.compuwave.toudin.models.User
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ToudinApplicationTest {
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
	fun kotlinSerializationHandlesSerializableModels() {
		val user = User(
			id = 1,
			email = "user@example.com",
			firstName = "Test",
			lastName = "User",
			avatarUrl = null,
		)

		assertEquals(
			"""{"id":1,"email":"user@example.com","firstName":"Test","lastName":"User","avatarUrl":null}""",
			Json.encodeToString(User.serializer(), user),
		)
	}
}
