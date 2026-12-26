package com.example.campushub.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CampusHubDatabase : RoomDatabase(){
    abstract fun eventDao(): EventDao
    companion object{
        @Volatile
        private var Instance : CampusHubDatabase?=null
        fun getDatabase(context: Context): CampusHubDatabase{
            return Instance?:synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CampusHubDatabase::class.java,"campushub.db"
                ).build()
                Instance=instance
                instance
            }
        }
    }
}