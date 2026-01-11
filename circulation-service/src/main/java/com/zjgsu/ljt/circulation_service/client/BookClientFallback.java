package com.zjgsu.ljt.circulation_service.client;

import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.BookDto;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BookClientFallback implements BookClient {
    
    @Override
    public ApiResponse<BookDto> getBookByIsbn(String isbn) {
        // 返回一个表示服务不可用的响�?
        return ApiResponse.error(503, "图书目录服务暂时不可用，无法获取图书信息（ISBN: " + isbn + "�?");
    }
    
    @Override
    public ApiResponse<BookDto> getBookById(String id) {
        // 返回一个表示服务不可用的响�?
        return ApiResponse.error(503, "图书目录服务暂时不可用，无法获取图书信息（ID: " + id + "�?");
    }
    
    @Override
    public ApiResponse<BookDto> partialUpdateBook(String id, Map<String, Object> updates) {
        // 返回一个表示服务不可用的响�?
        return ApiResponse.error(503, "图书目录服务暂时不可用，无法更新图书信息（ID: " + id + "�?");
    }
}
