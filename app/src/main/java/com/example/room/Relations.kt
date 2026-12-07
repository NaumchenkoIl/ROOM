package com.example.room

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class AuthorWithBooks(
    @Embedded val author: Author,
    @Relation(parentColumn = "id", entityColumn = "authorId")
    val books: List<Book>
)

data class ReaderWithBooks(
    @Embedded val reader: Reader,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = BookReaderCrossRef::class,
            parentColumn = "readerId",
            entityColumn = "bookId"
        )
    )
    val books: List<Book>
)