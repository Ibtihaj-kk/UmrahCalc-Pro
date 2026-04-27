package com.umrahcalc.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.umrahcalc.pro.data.model.UsersTable
import kotlinx.coroutines.flow.Flow

@Dao
interface UsersDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UsersTable)

    @Update
    suspend fun update(user: UsersTable)

    @Delete
    suspend fun delete(user: UsersTable)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UsersTable?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UsersTable?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<UsersTable?>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun getUserByEmailFlow(email: String): Flow<UsersTable?>

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    fun getAllUsers(): Flow<List<UsersTable>>

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    suspend fun getAllUsersList(): List<UsersTable>

    @Query("DELETE FROM users")
    suspend fun clearAllUsers()

    @Query("UPDATE users SET name = :name, phone = :phone, avatar_url = :avatarUrl, last_login_at = :lastLoginAt WHERE id = :id")
    suspend fun updateProfile(id: String, name: String?, phone: String?, avatarUrl: String?, lastLoginAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(user: UsersTable)

    @Query("SELECT last_sync_at FROM users WHERE id = :userId LIMIT 1")
    suspend fun getLastSyncAt(userId: String): Long?

    @Query("UPDATE users SET last_sync_at = :lastSyncAt WHERE id = :userId")
    suspend fun updateLastSyncAt(userId: String, lastSyncAt: Long)
}
