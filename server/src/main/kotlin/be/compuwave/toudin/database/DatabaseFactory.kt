package be.compuwave.toudin.database

import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase

object DatabaseFactory {
	private const val DEFAULT_URL = "r2dbc:h2:mem:///toudin;DB_CLOSE_DELAY=-1"

	fun create(environment: Map<String, String> = System.getenv()): R2dbcDatabase {
		val url = environment["DATABASE_URL"]?.takeIf(String::isNotBlank) ?: DEFAULT_URL
		val user = environment["DATABASE_USER"]
		val password = environment["DATABASE_PASSWORD"]
		return if (user == null && password == null) {
			R2dbcDatabase.connect(url = url)
		} else {
			R2dbcDatabase.connect(url = url, user = user.orEmpty(), password = password.orEmpty())
		}
	}
}