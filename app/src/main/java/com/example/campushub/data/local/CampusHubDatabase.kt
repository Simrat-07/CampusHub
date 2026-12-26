package com.example.campushub.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EventEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CampusHubDatabase : RoomDatabase(){
    abstract fun eventDao(): EventDao
    companion object{
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE events ADD COLUMN imageUrl TEXT")
                db.execSQL("ALTER TABLE events ADD COLUMN authorId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE events ADD COLUMN authorName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE events ADD COLUMN timestamp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE events ADD COLUMN attendeesJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        @Volatile
        private var Instance : CampusHubDatabase?=null
        fun getDatabase(context: Context): CampusHubDatabase{
            return Instance?:synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CampusHubDatabase::class.java,"campushub.db"
                ).addMigrations(MIGRATION_1_2).build()
                Instance=instance
                instance
            }
        }
    }
}