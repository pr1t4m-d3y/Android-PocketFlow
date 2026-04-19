package com.pritam.pocketflow.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        TransactionEntity::class,
        FriendEntity::class,
        FriendTransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PocketFlowDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun friendDao(): FriendDao

    companion object {
        @Volatile
        private var INSTANCE: PocketFlowDatabase? = null

        fun getDatabase(context: Context): PocketFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PocketFlowDatabase::class.java,
                    "pocketflow_database"
                )
                .fallbackToDestructiveMigration() // Simple for prototype/initial port
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
