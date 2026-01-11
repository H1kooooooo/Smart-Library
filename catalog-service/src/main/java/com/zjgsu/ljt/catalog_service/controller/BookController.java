package com.zjgsu.ljt.catalog_service.controller;

import com.zjgsu.ljt.catalog_service.common.ApiResponse;
import com.zjgsu.ljt.catalog_service.model.Book;
import com.zjgsu.ljt.catalog_service.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    // 获取所有图�?
    @GetMapping
    public ResponseEntity<ApiResponse<List<Book>>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        return ResponseEntity.ok(ApiResponse.success(books));
    }

    // 搜索图书
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Book>>> searchBooks(
            @RequestParam(required = false) String authorId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {

        if (authorId != null && !authorId.trim().isEmpty()) {
            List<Book> books = bookService.getBooksByAuthor(authorId);
            return ResponseEntity.ok(ApiResponse.success(books));
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Book> books = bookService.searchBooksByTitle(keyword);
            return ResponseEntity.ok(ApiResponse.success(books));
        }

        if (category != null && !category.trim().isEmpty()) {
            List<Book> books = bookService.getBooksByCategory(category);
            return ResponseEntity.ok(ApiResponse.success(books));
        }

        return ResponseEntity.status(400)
                .body(ApiResponse.error(400, "必须提供authorId、keyword或category参数"));
    }

    // 根据ISBN查询
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<ApiResponse<Book>> getBookByIsbn(@PathVariable String isbn) {
        return bookService.getBookByIsbn(isbn)
                .map(book -> ResponseEntity.ok(ApiResponse.success(book)))
                .orElse(ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "图书不存�? " + isbn)));
    }

    // 获取可借阅图书
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Book>>> getAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        return ResponseEntity.ok(ApiResponse.success(books));
    }

    // 根据ID获取图书
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Book>> getBookById(@PathVariable String id) {
        return bookService.getBookById(id)
                .map(book -> ResponseEntity.ok(ApiResponse.success(book)))
                .orElse(ResponseEntity.status(404)
                        .body(ApiResponse.error(404, "图书不存�?")));
    }

    // 创建图书
    @PostMapping
    public ResponseEntity<ApiResponse<Book>> createBook(@Valid @RequestBody Book book) {
        try {
            Book createdBook = bookService.createBook(book);
            return ResponseEntity.status(201)
                    .body(ApiResponse.created("图书创建成功", createdBook));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    // 更新图书
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Book>> updateBook(
            @PathVariable String id,
            @Valid @RequestBody Book book) {
        try {
            Book updatedBook = bookService.updateBook(id, book);
            return ResponseEntity.ok(ApiResponse.success("图书更新成功", updatedBook));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("不存�?")) {
                return ResponseEntity.status(404)
                        .body(ApiResponse.error(404, e.getMessage()));
            }
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    // 部分更新图书（用于更新可借阅数量等字段）
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Book>> partialUpdateBook(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {
        try {
            Book book = bookService.getBookById(id)
                    .orElseThrow(() -> new IllegalArgumentException("图书不存�? " + id));

            // 只更新提供的字段
            if (updates.containsKey("available")) {
                book.setAvailable((Integer) updates.get("available"));
            }
            if (updates.containsKey("title")) {
                book.setTitle((String) updates.get("title"));
            }
            if (updates.containsKey("stock")) {
                book.setStock((Integer) updates.get("stock"));
            }
            if (updates.containsKey("category")) {
                book.setCategory((String) updates.get("category"));
            }

            Book updatedBook = bookService.updateBook(id, book);
            return ResponseEntity.ok(ApiResponse.success("图书更新成功", updatedBook));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }

    // 删除图书
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable String id) {
        try {
            bookService.deleteBook(id);
            return ResponseEntity.ok(ApiResponse.noContent("图书删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }
}
