package com.example.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface LibraryDao {

    @Insert
    suspend fun insertAuthor(author: Author): Long

    @Insert
    suspend fun insertBook(book: Book): Long

    @Insert
    suspend fun insertReader(reader: Reader): Long

    @Insert
    suspend fun insertCrossRef(crossRef: BookReaderCrossRef)

    @Transaction
    @Query("SELECT * FROM authors")
    suspend fun getAuthorsWithBooks(): List<AuthorWithBooks>

    @Transaction
    @Query("SELECT * FROM readers")
    suspend fun getReadersWithBooks(): List<ReaderWithBooks>
}