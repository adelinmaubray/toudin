package be.compuwave.toudin

import be.compuwave.toudin.models.User
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.http.converter.json.KotlinSerializationJsonHttpMessageConverter
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter

@SpringBootTest
class ToudinApplicationTest {
	@Autowired
	private lateinit var requestMappingHandlerAdapter: RequestMappingHandlerAdapter

	@Test
	fun kotlinSerializationHandlesSerializableModels() {
		val selectedConverter = requestMappingHandlerAdapter.messageConverters.firstOrNull {
			it.canWrite(User::class.java, MediaType.APPLICATION_JSON)
		}

		assertTrue(selectedConverter is KotlinSerializationJsonHttpMessageConverter)
	}
}
