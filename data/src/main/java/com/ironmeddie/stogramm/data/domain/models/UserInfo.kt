package com.ironmeddie.stogramm.data.domain.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "User")
data class UserInfo(
    @PrimaryKey(autoGenerate = false)
    val id: String = "",
    val username: String? = "",
    val firstname: String? = "",
    val secondname: String? = "",
    val age: String? = "",
    val email: String? = "",
    val sex: String? = "",
    val avatarUrl: String? = "",
    val about: String = ""
) : Serializable

//@Entity(tableName = "User")
//data class UserInfo(
//    @PrimaryKey
//    val id: String = "",
//
//    @ColumnInfo(name = "username")
//    val username: String = "",
//
//    @ColumnInfo(name = "firstname")
//    val firstname: String = "",
//
//    @ColumnInfo(name = "secondname")
//    val secondname: String = "",
//
//    @ColumnInfo(name = "age")
//    val age: String = "", // Consider using Int if age is numeric
//
//    @ColumnInfo(name = "email")
//    val email: String= "",
//
//    @ColumnInfo(name = "sex")
//    val sex: String= "",
//
//    @ColumnInfo(name = "avatarUrl")
//    val avatarUrl: String= "",
//
//    @ColumnInfo(name = "about")
//    val about: String= ""
//) : Serializable