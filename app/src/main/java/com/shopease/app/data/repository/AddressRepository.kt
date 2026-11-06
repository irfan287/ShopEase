package com.shopease.app.data.repository

import com.shopease.app.data.local.AddressDao
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.toAddress
import com.shopease.app.data.local.toEntity
import com.shopease.app.data.model.Address
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface AddressRepository {
    val addresses: Flow<List<Address>>          // the logged-in user's addresses, default first
    suspend fun getAddress(id: Int): Address?
    suspend fun save(address: Address)          // id 0 = add, otherwise update
    suspend fun delete(id: Int)
    suspend fun setDefault(id: Int)
}

class AddressRepositoryImpl @Inject constructor(
    private val addressDao: AddressDao,
    private val sessionManager: SessionManager
) : AddressRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val addresses: Flow<List<Address>> = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(emptyList())
        } else {
            addressDao.observeAddresses(user.email).map { list -> list.map { it.toAddress() } }
        }
    }

    override suspend fun getAddress(id: Int): Address? {
        val email = currentEmail() ?: return null
        return addressDao.getById(id, email)?.toAddress()
    }

    override suspend fun save(address: Address) {
        val email = currentEmail() ?: return
        val entity = address.toEntity(email)
        if (address.id == 0) addressDao.addAddress(entity) else addressDao.updateAddress(entity)
    }

    override suspend fun delete(id: Int) {
        val email = currentEmail() ?: return
        addressDao.deleteAddress(id, email)
    }

    override suspend fun setDefault(id: Int) {
        val email = currentEmail() ?: return
        addressDao.setDefault(id, email)
    }

    private suspend fun currentEmail(): String? = sessionManager.currentUser.first()?.email
}
