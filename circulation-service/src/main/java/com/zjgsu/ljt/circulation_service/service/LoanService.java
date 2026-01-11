package com.zjgsu.ljt.circulation_service.service;

import com.zjgsu.ljt.circulation_service.client.UserClient;
import com.zjgsu.ljt.circulation_service.client.BookClient;
import com.zjgsu.ljt.circulation_service.common.ApiResponse;
import com.zjgsu.ljt.circulation_service.model.Loan;
import com.zjgsu.ljt.circulation_service.model.UserDto;
import com.zjgsu.ljt.circulation_service.model.BookDto;
import com.zjgsu.ljt.circulation_service.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserClient userClient;

    @Autowired
    private BookClient bookClient;

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public List<Loan> getLoansByBookId(String bookId) {
        return loanRepository.findByBookId(bookId);
    }

    public List<Loan> getLoansByUserId(String userId) {
        return loanRepository.findByUserId(userId);
    }

    @Transactional
    public Loan borrowBook(String bookIsbn, String userId) {
        log.info("开始借阅图书: bookIsbn={}, userId={}", bookIsbn, userId);

        // 1. 使用Feign Client调用用户服务验证用户存在
        log.info("调用用户服务获取用户信息: userId={}", userId);
        ApiResponse<UserDto> userResponse;
        try {
            userResponse = userClient.getUserById(userId);
            log.info("用户服务调用成功，响�? code={}, message={}", 
                userResponse != null ? userResponse.getCode() : "null",
                userResponse != null ? userResponse.getMessage() : "null");
        } catch (Exception e) {
            log.error("调用用户服务异常: userId={}, 异常类型: {}, 消息: {}", 
                userId, e.getClass().getName(), e.getMessage());
            // 首先检查是否是连接错误（服务不可用�?
            if (isConnectionError(e)) {
                log.error("用户服务连接失败（服务不可用�? userId={}, error={}", userId, e.getMessage());
                throw new IllegalArgumentException("用户服务暂时不可用，请稍后重�?");
            }
            
            // 检查是否是404错误（用户不存在�?
            String errorMessage = extractErrorMessageFromException(e, "用户");
            if (errorMessage != null && errorMessage.contains("不存�?")) {
                log.error("用户不存�? {}, 错误: {}", userId, errorMessage);
                throw new IllegalArgumentException("用户不存�? " + userId);
            }
            
            // 其他所有异常都视为服务不可�?
            log.error("调用用户服务失败: userId={}, error={}", userId, e.getMessage());
            throw new IllegalArgumentException("用户服务暂时不可用，请稍后重�?");
        }
        
        // 检查Fallback返回�?03响应
        if (userResponse != null && userResponse.getCode() == 503) {
            log.error("用户服务不可用（熔断器触发）: userId={}, 响应: code={}, message={}", 
                userId, userResponse.getCode(), userResponse.getMessage());
            throw new IllegalArgumentException(userResponse.getMessage());
        }
        
        if (userResponse == null || userResponse.getCode() != 200) {
            log.error("用户不存�? {}, 响应: code={}, message={}", 
                userId, 
                userResponse != null ? userResponse.getCode() : "null",
                userResponse != null ? userResponse.getMessage() : "null");
            
            // 检查是否是服务不可用错�?
            if (userResponse != null && userResponse.getMessage() != null &&
                userResponse.getMessage().contains("用户服务暂时不可�?")) {
                throw new IllegalArgumentException(userResponse.getMessage());
            }
            
            throw new IllegalArgumentException("用户不存�? " + userId);
        }
        log.info("用户验证成功: {}", userId);

        // 2. 使用Feign Client调用图书目录服务验证图书
        log.info("调用图书服务获取图书信息: bookIsbn={}", bookIsbn);
        ApiResponse<BookDto> bookResponse;
        try {
            bookResponse = bookClient.getBookByIsbn(bookIsbn);
        } catch (Exception e) {
            // 检查是否是连接错误（服务不可用�?
            if (isConnectionError(e)) {
                log.error("图书服务连接失败（服务不可用�? bookIsbn={}, error={}", bookIsbn, e.getMessage());
                throw new IllegalArgumentException("图书目录服务暂时不可用，请稍后重�?");
            }
            
            // 从异常信息中提取更具体的错误信息
            String errorMessage = extractErrorMessageFromException(e, "图书");
            if (errorMessage != null && errorMessage.contains("不存�?")) {
                log.error("图书不存�? {}, 错误: {}", bookIsbn, errorMessage);
                throw new IllegalArgumentException("图书不存�? " + bookIsbn);
            }
            log.error("调用图书服务失败: bookIsbn={}, error={}", bookIsbn, e.getMessage());
            throw new IllegalArgumentException("图书目录服务暂时不可用，请稍后重�?");
        }
        
        if (bookResponse == null) {
            log.error("图书服务返回空响�? bookIsbn={}", bookIsbn);
            throw new IllegalArgumentException("图书目录服务暂时不可用，请稍后重�?");
        }
        
        if (bookResponse.getCode() == 404) {
            log.error("图书不存�? {}, 响应: {}", bookIsbn, bookResponse);
            throw new IllegalArgumentException("图书不存�? " + bookIsbn);
        } else if (bookResponse.getCode() != 200) {
            log.error("图书服务错误: bookIsbn={}, 响应: {}", bookIsbn, bookResponse);
            throw new IllegalArgumentException(bookResponse.getMessage());
        }
        
        BookDto bookDto = bookResponse.getData();
        if (bookDto == null) {
            log.error("图书数据为空: bookIsbn={}", bookIsbn);
            throw new IllegalArgumentException("图书数据获取失败");
        }
        
        String bookId = bookDto.getId();
        Integer totalCopies = bookDto.getStock();
        Integer availableCopies = bookDto.getAvailable();

        log.info("图书信息: bookId={}, totalCopies={}, availableCopies={}", bookId, totalCopies, availableCopies);

        // 3. 检查图书库�?
        if (availableCopies <= 0) {
            log.warn("图书库存不足: bookId={}", bookId);
            throw new IllegalArgumentException("图书库存不足");
        }

        // 4. 检查用户借阅限制
        UserDto userDto = userResponse.getData();
        if (userDto.getCurrentLoans() >= userDto.getMaxLoans()) {
            log.warn("用户借阅数量已达上限: userId={}, currentLoans={}, maxLoans={}", 
                userId, userDto.getCurrentLoans(), userDto.getMaxLoans());
            throw new IllegalArgumentException("用户借阅数量已达上限");
        }

        // 5. 检查重复借阅
        if (loanRepository.existsByBookIdAndUserIdAndStatus(
                bookId, userId, Loan.LoanStatus.ACTIVE)) {
            log.warn("用户已借阅该图�? userId={}, bookId={}", userId, bookId);
            throw new IllegalArgumentException("用户已借阅该图�?");
        }

        // 6. 创建借阅记录
        Loan loan = new Loan();
        loan.setBookId(bookId);
        loan.setUserId(userId);
        loan.setStatus(Loan.LoanStatus.ACTIVE);

        Loan savedLoan = loanRepository.save(loan);
        log.info("借阅记录创建成功: loanId={}", savedLoan.getId());

        // 7. 更新图书的可借数�?
        updateBookAvailableCopies(bookId, availableCopies - 1);

        // 8. 更新用户的当前借阅数量
        updateUserCurrentLoans(userId, userDto.getCurrentLoans() + 1);

        return savedLoan;
    }

    @Transactional
    public void returnBook(String loanId) {
        log.info("开始归还图�? loanId={}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("借阅记录不存�? " + loanId));

        if (loan.getStatus() != Loan.LoanStatus.ACTIVE) {
            log.warn("借阅记录不是活跃状�? loanId={}, status={}", loanId, loan.getStatus());
            throw new IllegalArgumentException("借阅记录不是活跃状�?");
        }

        String bookId = loan.getBookId();
        String userId = loan.getUserId();
        
        // 更新借阅记录状�?
        loan.setStatus(Loan.LoanStatus.RETURNED);
        loanRepository.save(loan);
        log.info("借阅记录状态更新为RETURNED: loanId={}", loanId);

        // 获取图书当前可借数量并更新
        try {
            ApiResponse<BookDto> bookResponse = bookClient.getBookById(bookId);
            if (bookResponse != null && bookResponse.getCode() == 200 && bookResponse.getData() != null) {
                int currentAvailableCopies = bookResponse.getData().getAvailable();
                updateBookAvailableCopies(bookId, currentAvailableCopies + 1);
                log.info("图书可借数量更�? bookId={}, newAvailableCopies={}", bookId, currentAvailableCopies + 1);
            }
        } catch (Exception e) {
            log.error("获取图书信息失败: bookId={}, error={}", bookId, e.getMessage());
        }

        // 更新用户的当前借阅数量
        try {
            ApiResponse<UserDto> userResponse = userClient.getUserById(userId);
            if (userResponse != null && userResponse.getCode() == 200 && userResponse.getData() != null) {
                int currentLoans = userResponse.getData().getCurrentLoans();
                updateUserCurrentLoans(userId, Math.max(0, currentLoans - 1));
                log.info("用户借阅数量更新: userId={}, newCurrentLoans={}", userId, Math.max(0, currentLoans - 1));
            }
        } catch (Exception e) {
            log.error("获取用户信息失败: userId={}, error={}", userId, e.getMessage());
        }

        log.info("归还完成: loanId={}", loanId);
    }

    @Transactional
    public void renewLoan(String loanId) {
        log.info("开始续借图�? loanId={}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("借阅记录不存�? " + loanId));

        if (loan.getStatus() != Loan.LoanStatus.ACTIVE) {
            log.warn("借阅记录不是活跃状�? loanId={}, status={}", loanId, loan.getStatus());
            throw new IllegalArgumentException("借阅记录不是活跃状�?");
        }

        if (loan.getRenewalCount() >= 3) {
            log.warn("续借次数已达上�? loanId={}, renewalCount={}", loanId, loan.getRenewalCount());
            throw new IllegalArgumentException("续借次数已达上�?");
        }

        // 更新续借次数和应还日期
        loan.setRenewalCount(loan.getRenewalCount() + 1);
        // 假设每次续借延�?4�?
        loan.setDueDate(loan.getDueDate().plusDays(14));
        loanRepository.save(loan);
        
        log.info("续借成�? loanId={}, newRenewalCount={}, newDueDate={}", 
            loanId, loan.getRenewalCount(), loan.getDueDate());
    }

    private void updateBookAvailableCopies(String bookId, int newCount) {
        Map<String, Object> updateData = Map.of("available", newCount);
        try {
            // 使用Feign Client更新图书可借数�?
            ApiResponse<BookDto> response = bookClient.partialUpdateBook(bookId, updateData);
            if (response.getCode() == 200) {
                log.info("图书可借数量更新成�? bookId={}, newCount={}", bookId, newCount);
            } else {
                log.error("图书可借数量更新失�? bookId={}, response={}", bookId, response);
            }
        } catch (Exception e) {
            log.error("更新图书可借数量失�? bookId={}, error={}", bookId, e.getMessage());
        }
    }

    private void updateUserCurrentLoans(String userId, int newCount) {
        Map<String, Object> updateData = Map.of("currentLoans", newCount);
        try {
            // 使用Feign Client更新用户借阅数量
            ApiResponse<UserDto> response = userClient.partialUpdateUser(userId, updateData);
            if (response.getCode() == 200) {
                log.info("用户借阅数量更新成功: userId={}, newCount={}", userId, newCount);
            } else {
                log.error("用户借阅数量更新失败: userId={}, response={}", userId, response);
            }
        } catch (Exception e) {
            log.error("更新用户借阅数量失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    public boolean hasUserLoans(String userId) {
        return loanRepository.hasActiveLoansByUserId(userId);
    }

    public int getBookLoanCount(String bookId) {
        return loanRepository.countActiveByBookId(bookId);
    }

    public boolean isBookBorrowedByUser(String bookId, String userId) {
        return loanRepository.existsByBookIdAndUserIdAndStatus(
                bookId, userId, Loan.LoanStatus.ACTIVE);
    }

    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdueLoans();
    }

    /**
     * 检查异常是否是连接错误（服务不可用�?
     * @param e 异常
     * @return 如果是连接错误返回true，否则返回false
     */
    private boolean isConnectionError(Exception e) {
        if (e == null) {
            return false;
        }
        
        String errorMessage = e.getMessage();
        if (errorMessage == null) {
            return false;
        }
        
        // 检查常见的连接错误关键�?
        String lowerErrorMessage = errorMessage.toLowerCase();
        return lowerErrorMessage.contains("connection") ||
               lowerErrorMessage.contains("connect") ||
               lowerErrorMessage.contains("timeout") ||
               lowerErrorMessage.contains("refused") ||
               lowerErrorMessage.contains("unavailable") ||
               lowerErrorMessage.contains("available") ||
               lowerErrorMessage.contains("no servers") ||
               lowerErrorMessage.contains("failed") ||
               lowerErrorMessage.contains("error") ||
               lowerErrorMessage.contains("ioexception") ||
               lowerErrorMessage.contains("socket") ||
               lowerErrorMessage.contains("network") ||
               lowerErrorMessage.contains("loadbalancer") ||
               lowerErrorMessage.contains("load balancer");
    }

    /**
     * 从异常中提取错误信息
     * @param e 异常
     * @param resourceType 资源类型�?用户"�?图书"�?
     * @return 提取的错误信息，如果无法提取则返回null
     */
    private String extractErrorMessageFromException(Exception e, String resourceType) {
        if (e == null) {
            return null;
        }
        
        String errorMessage = e.getMessage();
        if (errorMessage == null) {
            return null;
        }
        
        // 检查是否包�?04错误
        if (errorMessage.contains("404")) {
            // 尝试从错误信息中提取JSON响应
            int jsonStart = errorMessage.indexOf('{');
            int jsonEnd = errorMessage.lastIndexOf('}');
            if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
                String jsonStr = errorMessage.substring(jsonStart, jsonEnd + 1);
                try {
                    // 简单提�?message"字段
                    int messageStart = jsonStr.indexOf("\"message\":\"");
                    if (messageStart != -1) {
                        messageStart += "\"message\":\"".length();
                        int messageEnd = jsonStr.indexOf("\"", messageStart);
                        if (messageEnd != -1) {
                            return jsonStr.substring(messageStart, messageEnd);
                        }
                    }
                } catch (Exception ex) {
                    log.warn("无法解析错误信息中的JSON: {}", jsonStr);
                }
            }
            
            // 如果无法解析JSON，返回默认错误信�?
            return resourceType + "不存�?";
        }
        
        return null;
    }
}
