package com.ironmeddie.stogramm.data.data.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ironmeddie.stogramm.data.domain.models.UserInfo

@Database(entities = [UserInfo::class], version = 1, exportSchema = true)
abstract class UserDB : RoomDatabase() {
    abstract fun getUserDAO(): UserDao
}