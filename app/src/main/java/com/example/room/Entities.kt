package com.example.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "authors")
data class Author(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val authorId: Long
)

@Entity(tableName = "readers")
data class Reader(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    tableName = "book_reader_cross_ref",
    primaryKeys = ["bookId", "readerId"]
)
data class BookReaderCrossRef(
    val bookId: Long,
    val readerId: Long
)