package be.compuwave.toudin.repositories

import be.compuwave.toudin.database.UserDao
import be.compuwave.toudin.database.UserTable
import be.compuwave.toudin.models.User
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

@Singleton
class UserRepository(private val database: R2dbcDatabase) {
	private val initializationLock = Mutex()
	private var initialized = false

	suspend fun findAll(): List<User> {
		ensureTable()
		return suspendTransaction(db = database) {
			UserDao.all().toList().map { it.toUser() }
		}
	}

	suspend fun findById(id: Uuid): User? {
		ensureTable()
		return suspendTransaction(db = database) {
			UserDao.findById(id)?.toUser()
		}
	}

	suspend fun create(user: User): User? {
		ensureTable()
		return suspendTransaction(db = database) {
			val entity = user.id?.let { id ->
				if (UserDao.findById(id) != null) return@suspendTransaction null
				UserDao.newSuspend(id) { updateProperties(user) }
			} ?: UserDao.newSuspend { updateProperties(user) }
			entity.toUser()
		}
	}

	suspend fun update(user: User): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = user.id?.let { UserDao.findById(it) } ?: return@suspendTransaction false
			record.updateProperties(user)
			true
		}
	}

	suspend fun delete(id: Uuid): Boolean {
		ensureTable()
		return suspendTransaction(db = database) {
			val record = UserDao.findById(id) ?: return@suspendTransaction false
			record.delete()
			true
		}
	}

	private suspend fun ensureTable() {
		if (initialized) return
		initializationLock.lock()
		try {
			if (!initialized) {
				suspendTransaction(db = database) {
					SchemaUtils.create(UserTable)
				}
				initialized = true
			}
		} finally {
			initializationLock.unlock()
		}
	}

	private fun UserDao.updateProperties(user: User) {
		name = user.name
		firstName = user.firstName
		email = user.email
		avatar = user.avatar
	}

	private fun UserDao.toUser(): User = User(
		id = id.value,
		name = name,
		firstName = firstName,
		email = email,
		avatar = avatar,
	)
}