package com.example.room

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var dao: LibraryDao

    private lateinit var etAuthor: EditText
    private lateinit var etBookTitle: EditText
    private lateinit var etReader: EditText
    private lateinit var etBookIdForLink: EditText
    private lateinit var etReaderIdForLink: EditText
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dao = LibraryDatabase.getDatabase(this).libraryDao()

        etAuthor = findViewById(R.id.etAuthor)
        etBookTitle = findViewById(R.id.etBookTitle)
        etReader = findViewById(R.id.etReader)
        etBookIdForLink = findViewById(R.id.etBookIdForLink)
        etReaderIdForLink = findViewById(R.id.etReaderIdForLink)
        tvResult = findViewById(R.id.tvResult)

        findViewById<Button>(R.id.btnAddAuthorWithBook).setOnClickListener {
            val authorName = etAuthor.text.toString().trim()
            val bookTitle = etBookTitle.text.toString().trim()
            if (authorName.isEmpty() || bookTitle.isEmpty()) {
                Toast.makeText(this, "Заполните автора и книгу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val authorId = dao.insertAuthor(Author(name = authorName))
                dao.insertBook(Book(title = bookTitle, authorId = authorId))
                etAuthor.text.clear()
                etBookTitle.text.clear()
                Toast.makeText(this@MainActivity, "Автор и книга добавлены", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAddReader).setOnClickListener {
            val readerName = etReader.text.toString().trim()
            if (readerName.isEmpty()) {
                Toast.makeText(this, "Введите имя читателя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val id = dao.insertReader(Reader(name = readerName))
                etReader.text.clear()
                Toast.makeText(this@MainActivity, "Читатель добавлен, id=$id", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnLink).setOnClickListener {
            val bookId = etBookIdForLink.text.toString().toLongOrNull()
            val readerId = etReaderIdForLink.text.toString().toLongOrNull()
            if (bookId == null || readerId == null) {
                Toast.makeText(this, "Введите числовые ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                dao.insertCrossRef(BookReaderCrossRef(bookId = bookId, readerId = readerId))
                etBookIdForLink.text.clear()
                etReaderIdForLink.text.clear()
                Toast.makeText(this@MainActivity, "Связь создана", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnShow).setOnClickListener {
            lifecycleScope.launch {
                val sb = StringBuilder()

                sb.append("Авторы и книги (1:M)\n")
                dao.getAuthorsWithBooks().forEach { awb ->
                    sb.append("Автор: ${awb.author.name} (id=${awb.author.id})\n")
                    awb.books.forEach { sb.append("  - [${it.id}] ${it.title}\n") }
                    sb.append("\n")
                }

                sb.append("Читатели и книги (M:M)\n")
                dao.getReadersWithBooks().forEach { rwb ->
                    sb.append("Читатель: ${rwb.reader.name} (id=${rwb.reader.id})\n")
                    if (rwb.books.isEmpty()) sb.append("  (нет книг)\n")
                    rwb.books.forEach { sb.append("  - [${it.id}] ${it.title}\n") }
                    sb.append("\n")
                }

                tvResult.text = sb.toString()
            }
        }
    }
}