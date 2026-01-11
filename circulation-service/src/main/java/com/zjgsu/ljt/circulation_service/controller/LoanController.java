package com.zjgsu.ljt.circulation_service.controller;

import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.Loan;
import com.zjgsu.ljt.circulation_service.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @Autowired
    private RestTemplate restTemplate;
    
    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    private static final String USER_SERVICE_NAME = "user-service";
    private static final String CATALOG_SERVICE_NAME = "catalog-service";

    String containerName = System.getenv("CONTAINER_NAME");
    String externalPort = System.getenv("EXTERNAL_PORT");

    @GetMapping("/port")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPort() {
        Map<String, Object> containerData = new HashMap<>();
        containerData.put("containerName", containerName);
        containerData.put("port", externalPort);
        return ResponseEntity.ok(ApiResponse.success(containerData));
    }
    
    @GetMapping("/userport")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserPort() {
        try {
            String url = "http://" + USER_SERVICE_NAME + "/api/users/port";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("userService", response.getBody());
            
            return ResponseEntity.ok(ApiResponse.success(responseData));
        } catch (Exception e) {
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("circulationService", Map.of(
                "containerName", containerName,
                "port", externalPort
            ));
            errorData.put("userService", Map.of(
                "error", "无法连接到user-service: " + e.getMessage()
            ));
            return ResponseEntity.ok(ApiResponse.success(errorData));
        }
    }
    
    @GetMapping("/bookport")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBookPort() {
        try {
            String url = "http://" + CATALOG_SERVICE_NAME + "/api/books/port";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("catalogService", response.getBody());
            
            return ResponseEntity.ok(ApiResponse.success(responseData));
        } catch (Exception e) {
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("circulationService", Map.of(
                "containerName", containerName,
                "port", externalPort
            ));
            errorData.put("catalogService", Map.of(
                "error", "无法连接到catalog-service: " + e.getMessage()
            ));
            return ResponseEntity.ok(ApiResponse.success(errorData));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllLoans() {
        List<Loan> loans = loanService.getAllLoans();
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("loans", loans);
        return ResponseEntity.ok(ApiResponse.success(responseData));
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<ApiResponse<List<Loan>>> getLoansByBookId(
            @PathVariable String bookId) {
        List<Loan> loans = loanService.getLoansByBookId(bookId);
        return ResponseEntity.ok(ApiResponse.success(loans));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Loan>>> getLoansByUserId(
            @PathVariable String userId) {
        List<Loan> loans = loanService.getLoansByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(loans));
    }

    @PostMapping("/borrow")
    public ResponseEntity<ApiResponse<Loan>> borrowBook(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Username", required = false) String username,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestBody Map<String, String> request) {
        try {
            String bookIsbn = request.get("bookIsbn");
            String borrowerId = request.get("userId");

            if (bookIsbn == null || borrowerId == null) {
                return ResponseEntity.status(400)
                        .body(ApiResponse.error(400, "bookIsbn和userId不能为空"));
            }

            // 记录网关传递的用户信息（用于调试和审计�?
            if (userId != null || username != null || userRole != null) {
                log.info("借阅请求 - 用户信息: userId={}, username={}, role={}, bookIsbn={}, borrowerId={}",
                        userId, username, userRole, bookIsbn, borrowerId);
            }

            Loan loan = loanService.borrowBook(bookIsbn, borrowerId);
            return ResponseEntity.status(201)
                    .body(ApiResponse.success("借阅成功", loan));
        } catch (IllegalArgumentException e) {
            // 检查是否是服务不可用错�?
            String message = e.getMessage();
            if (message != null && 
                (message.startsWith("用户服务暂时不可�?") ||
                 message.startsWith("图书目录服务暂时不可�?") ||
                 message.contains("服务暂时不可�?") ||
                 message.contains("用户服务暂时不可�?") ||
                 message.contains("图书目录服务暂时不可�?"))) {
                // 服务不可用错误，重新抛出，让GlobalExceptionHandler处理
                throw e;
            }
            
            // 其他业务错误
            int statusCode = e.getMessage().contains("不存�?") ? 404 : 400;
            return ResponseEntity.status(statusCode)
                    .body(ApiResponse.error(statusCode, e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(503)
                    .body(ApiResponse.error(503, "服务暂时不可�? " + e.getMessage()));
        }
    }

    @PostMapping("/return/{loanId}")
    public ResponseEntity<ApiResponse<String>> returnBook(
            @PathVariable String loanId) {
        try {
            loanService.returnBook(loanId);
            return ResponseEntity.ok(ApiResponse.success("归还成功"));
        } catch (IllegalArgumentException e) {
            int statusCode = e.getMessage().contains("不存�?") ? 404 : 400;
            return ResponseEntity.status(statusCode)
                    .body(ApiResponse.error(statusCode, e.getMessage()));
        }
    }

    @PostMapping("/renew/{loanId}")
    public ResponseEntity<ApiResponse<String>> renewLoan(
            @PathVariable String loanId) {
        try {
            loanService.renewLoan(loanId);
            return ResponseEntity.ok(ApiResponse.success("续借成�?"));
        } catch (IllegalArgumentException e) {
            int statusCode = e.getMessage().contains("不存�?") ? 404 : 400;
            return ResponseEntity.status(statusCode)
                    .body(ApiResponse.error(statusCode, e.getMessage()));
        }
    }

    @GetMapping("/count/{bookId}")
    public ResponseEntity<ApiResponse<Integer>> getBookLoanCount(
            @PathVariable String bookId) {
        int count = loanService.getBookLoanCount(bookId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @GetMapping("/isBorrowed")
    public ResponseEntity<ApiResponse<Boolean>> isBookBorrowedByUser(
            @RequestParam String bookId,
            @RequestParam String userId) {
        boolean borrowed = loanService.isBookBorrowedByUser(bookId, userId);
        return ResponseEntity.ok(ApiResponse.success(borrowed));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<Loan>>> getOverdueLoans() {
        List<Loan> overdueLoans = loanService.getOverdueLoans();
        return ResponseEntity.ok(ApiResponse.success(overdueLoans));
    }
}
