package com.example.phoneshopsm.data.repository

import com.example.phoneshopsm.data.local.dao.UserDao
import com.example.phoneshopsm.data.local.datastore.SessionManager
import com.example.phoneshopsm.data.local.entity.User
import com.example.phoneshopsm.utils.SecurityUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {
    /**
     * Attempts to log in a user with the provided credentials.
     * Returns true on success, false on failure.
     */
    suspend fun login(username: String, passwordPlain: String): Boolean {
        val user = userDao.getUserByUsername(username) ?: return false
        if (!user.isActive) return false

        val hashedInput = SecurityUtils.hashPassword(passwordPlain)
        if (user.passwordHash == hashedInput) {
            sessionManager.saveSession(user.id, user.username, user.role)
            return true
        }
        return false
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)

    suspend fun insertUser(user: User): Long = userDao.insertUser(user)

    fun getAllUsersFlow(): Flow<List<User>> = userDao.getAllUsersFlow()
}
