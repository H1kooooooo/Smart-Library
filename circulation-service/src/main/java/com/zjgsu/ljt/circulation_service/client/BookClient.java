package com.zjgsu.ljt.circulation_service.client;

import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(
    name = "catalog-service",
    fallback = BookClientFallback.class
)
public interface BookClient {
    
    @GetMapping("/api/books/isbn/{isbn}")
    ApiResponse<BookDto> getBookByIsbn(@PathVariable("isbn") String isbn);
    
    @GetMapping("/api/books/{id}")
    ApiResponse<BookDto> getBookById(@PathVariable("id") String id);
    
    @PatchMapping("/api/books/{id}")
    ApiResponse<BookDto> partialUpdateBook(
        @PathVariable("id") String id,
        @RequestBody Map<String, Object> updates);
}
