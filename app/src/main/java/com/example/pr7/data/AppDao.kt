package com.example.pr7.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface AppDao {
    @Query("SELECT * FROM furniture_types")
    fun getAllFurniture(): LiveData<List<FurnitureType>>
    @Insert suspend fun insertFurniture(item: FurnitureType)
    @Delete suspend fun deleteFurniture(item: FurnitureType)
    @Query("SELECT COUNT(*) FROM furniture_types") suspend fun getFurnitureCount(): Int
    @Query("DELETE FROM furniture_types") suspend fun clearFurniture()

    @Query("SELECT * FROM suppliers")
    fun getAllSuppliers(): LiveData<List<Supplier>>
    @Query("SELECT * FROM suppliers WHERE name LIKE :query")
    fun searchSuppliers(query: String): LiveData<List<Supplier>>
    @Insert suspend fun insertSupplier(item: Supplier)
    @Delete suspend fun deleteSupplier(item: Supplier)

    @Query("SELECT * FROM clients")
    fun getAllClients(): LiveData<List<Client>>
    @Insert suspend fun insertClient(item: Client)

    @Query("SELECT * FROM orders")
    fun getAllOrders(): LiveData<List<Order>>
    @Insert suspend fun insertOrder(item: Order)
}