package com.zjgsu.ljt.catalog_service.service;

import com.zjgsu.ljt.catalog_service.model.Book;
import com.zjgsu.ljt.catalog_service.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Optional<Book> getBookById(String id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public Book createBook(Book book) {
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("ISBN已存? " + book.getIsbn());
        }
        return bookRepository.save(book);
    }

    public Book updateBook(String id, Book book) {
        if (!bookRepository.existsById(id)) {
            throw new IllegalArgumentException("图书不存? " + id);
        }

        Optional<Book> existingBook = bookRepository.findByIsbn(book.getIsbn());
        if (existingBook.isPresent() && !existingBook.get().getId().equals(id)) {
            throw new IllegalArgumentException("ISBN已存? " + book.getIsbn());
        }

        book.setId(id);
        return bookRepository.save(book);
    }

    public void deleteBook(String id) {
        if (!bookRepository.existsById(id)) {
            throw new IllegalArgumentException("图书不存? " + id);
        }
        bookRepository.deleteById(id);
    }

    @Transactional
    public void updateAvailableCount(String bookId, Integer available) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("图书不存? " + bookId));
        book.setAvailable(available);
        bookRepository.save(book);
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailableBooks();
    }

    public List<Book> getBooksByAuthor(String authorId) {
        return bookRepository.findByAuthorId(authorId);
    }

    public List<Book> searchBooksByTitle(String keyword) {
        return bookRepository.findByTitleContaining(keyword);
    }

    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category);
    }
}
