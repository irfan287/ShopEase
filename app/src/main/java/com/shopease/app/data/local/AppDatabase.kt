package com.shopease.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CartItemEntity::class,
        UserEntity::class,
        OrderEntity::class,
        WishlistEntity::class,
        AddressEntity::class,
        ChatMessageEntity::class
    ],
    version = 8, // 7 -> 8: cart belongs to a user
    exportSchema = false
)
@TypeConverters(OrderItemsConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun addressDao(): AddressDao
    abstract fun chatDao(): ChatDao

    companion object {
        // 7 -> 8: only cart_items is rebuilt with a userEmail column.
        // Users, orders, wishlist, addresses and chat history are kept.
        // Old cart rows belonged to no user, so they are dropped.
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS cart_items")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cart_items (
                        userEmail TEXT NOT NULL,
                        productId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        thumbnail TEXT NOT NULL,
                        price REAL NOT NULL,
                        mrp REAL NOT NULL,
                        quantity INTEGER NOT NULL,
                        addedAt INTEGER NOT NULL,
                        PRIMARY KEY(userEmail, productId)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
