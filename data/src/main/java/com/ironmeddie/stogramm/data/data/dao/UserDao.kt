package com.ironmeddie.stogramm.data.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ironmeddie.stogramm.data.domain.models.UserInfo


@Dao
interface UserDao {
    @Query("SELECT * FROM user")
    suspend fun getUserInfo(): UserInfo

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserInfo)

    @Query("DELETE FROM user")
    suspend fun delete()

}



