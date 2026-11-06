package com.shopease.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AddressDao {

    // Default address first, then newest
    @Query("SELECT * FROM addresses WHERE userEmail = :email ORDER BY isDefault DESC, createdAt DESC")
    abstract fun observeAddresses(email: String): Flow<List<AddressEntity>>

    @Query("SELECT * FROM addresses WHERE id = :id AND userEmail = :email")
    abstract suspend fun getById(id: Int, email: String): AddressEntity?

    @Query("SELECT COUNT(*) FROM addresses WHERE userEmail = :email")
    abstract suspend fun count(email: String): Int

    @Query("SELECT id FROM addresses WHERE userEmail = :email ORDER BY createdAt DESC LIMIT 1")
    abstract suspend fun newestId(email: String): Int?

    @Insert
    abstract suspend fun insert(entity: AddressEntity): Long

    @Update
    abstract suspend fun update(entity: AddressEntity)

    @Query("DELETE FROM addresses WHERE id = :id AND userEmail = :email")
    abstract suspend fun delete(id: Int, email: String)

    @Query("UPDATE addresses SET isDefault = 0 WHERE userEmail = :email")
    abstract suspend fun clearDefault(email: String)

    @Query("UPDATE addresses SET isDefault = 1 WHERE id = :id AND userEmail = :email")
    abstract suspend fun markDefault(id: Int, email: String)

    // The user's first address always becomes the default
    @Transaction
    open suspend fun addAddress(entity: AddressEntity): Long {
        val makeDefault = entity.isDefault || count(entity.userEmail) == 0
        if (makeDefault) clearDefault(entity.userEmail)
        return insert(entity.copy(isDefault = makeDefault))
    }

    // A default address stays default until another one is chosen
    @Transaction
    open suspend fun updateAddress(entity: AddressEntity) {
        val old = getById(entity.id, entity.userEmail) ?: return
        val makeDefault = entity.isDefault || old.isDefault
        if (makeDefault) clearDefault(entity.userEmail)
        update(entity.copy(isDefault = makeDefault, createdAt = old.createdAt))
    }

    // If the default is deleted, the newest remaining address becomes the default
    @Transaction
    open suspend fun deleteAddress(id: Int, email: String) {
        val wasDefault = getById(id, email)?.isDefault == true
        delete(id, email)
        if (wasDefault) newestId(email)?.let { markDefault(it, email) }
    }

    @Transaction
    open suspend fun setDefault(id: Int, email: String) {
        clearDefault(email)
        markDefault(id, email)
    }
}
