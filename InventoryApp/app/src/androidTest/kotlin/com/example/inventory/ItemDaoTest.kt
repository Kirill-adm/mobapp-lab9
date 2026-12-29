package com.example.inventory

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inventory.data.InventoryDatabase
import com.example.inventory.data.Item
import com.example.inventory.data.ItemDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Инструментальные тесты DAO на настоящем SQLite в памяти.
 *
 * allowMainThreadQueries() нужен потому, что тесты выполняются в
 * runBlocking прямо в инструментальном потоке, а не через диспетчер Room.
 */
@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private lateinit var itemDao: ItemDao
    private lateinit var inventoryDatabase: InventoryDatabase

    private val item1 = Item(1, "Apples", 10.0, 20)
    private val item2 = Item(2, "Bananas", 15.0, 97)

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        // База в памяти: каждый тест получает чистую схему, файл на диск не нужен.
        inventoryDatabase = Room.inMemoryDatabaseBuilder(context, InventoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        itemDao = inventoryDatabase.itemDao()
    }

    @After
    fun closeDb() {
        inventoryDatabase.close()
    }

    private suspend fun addOneItemToDb() {
        itemDao.insert(item1)
    }

    private suspend fun addTwoItemsToDb() {
        itemDao.insert(item1)
        itemDao.insert(item2)
    }

    @Test
    fun daoInsert_insertsItemIntoDB() = runBlocking {
        addOneItemToDb()
        val allItems = itemDao.getAllItems().first()
        assertEquals(listOf(item1), allItems)
    }

    @Test
    fun daoGetAllItems_returnsAllItemsFromDB() = runBlocking {
        addTwoItemsToDb()
        val allItems = itemDao.getAllItems().first()
        assertEquals(listOf(item1, item2), allItems)
    }

    @Test
    fun daoDelete_deletesItemFromDB() = runBlocking {
        addOneItemToDb()
        itemDao.delete(item1)
        assertEquals(emptyList<Item>(), itemDao.getAllItems().first())
    }

    @Test
    fun daoUpdate_updatesItemInDB() = runBlocking {
        addOneItemToDb()
        itemDao.update(item1.copy(price = 99.9))
        assertEquals(99.9, itemDao.getItem(item1.id).first()!!.price, 0.001)
    }
}
