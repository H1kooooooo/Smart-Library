#!/bin/bash

# 图书管理系统微服务测试脚本
# 测试 catalog-service (8082)

echo "=============================================="
echo "   图书管理系统微服务测试脚本"
echo "=============================================="
echo "开始时间: $(date)"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 基础URL
CATALOG_URL="http://localhost:8082"

# 函数：打印带颜色的消息
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 函数：检查服务是否可用
check_service_availability() {
    log_info "检查服务可用性..."

    # 检查 catalog-service
    if curl -s --head --request GET "$CATALOG_URL/api/books" | grep "200" > /dev/null; then
        log_success "catalog-service (8082) 服务正常"
    else
        log_error "catalog-service (8082) 服务不可用"
        exit 1
    fi
    echo ""
}

# 函数：测试图书目录服务
test_catalog_service() {
    log_info "=== 测试图书目录服务 ==="

    # 1. 创建图书 - 计算机科学导论
    log_info "1. 创建图书：计算机科学导论"
    BOOK_CS101=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-12345-6",
            "title": "Introduction to Computer Science",
            "author": {
                "id": "A001",
                "name": "Professor Zhang",
                "email": "zhang@example.edu.cn"
            },
            "publisher": "机械工业出版社",
            "publicationYear": 2023,
            "category": "计算机科学",
            "stock": 10,
            "available": 10
        }')
    echo "响应: $BOOK_CS101"

    # 2. 创建图书 - 数据结构与算法
    log_info "2. 创建图书：数据结构与算法"
    BOOK_CS201=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-23456-7",
            "title": "Data Structures and Algorithms",
            "author": {
                "id": "A002",
                "name": "Professor Li",
                "email": "li@example.edu.cn"
            },
            "publisher": "清华大学出版社",
            "publicationYear": 2022,
            "category": "计算机科学",
            "stock": 8,
            "available": 8
        }')
    echo "响应: $BOOK_CS201"

    # 3. 创建图书 - 数据库系统原理
    log_info "3. 创建图书：数据库系统原理"
    BOOK_CS301=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-34567-8",
            "title": "Database System Principles",
            "author": {
                "id": "A003",
                "name": "Professor Wang",
                "email": "wang@example.edu.cn"
            },
            "publisher": "人民邮电出版社",
            "publicationYear": 2021,
            "category": "数据库",
            "stock": 5,
            "available": 5
        }')
    echo "响应: $BOOK_CS301"

    # 4. 获取所有图书
    log_info "4. 获取所有图书"
    ALL_BOOKS=$(curl -s -X GET "$CATALOG_URL/api/books")
    echo "所有图书: $ALL_BOOKS"

    # 提取图书ID用于后续测试
    CS101_ID=$(echo $BOOK_CS101 | grep -o '"id":"[^"]*' | cut -d'"' -f4)
    CS201_ID=$(echo $BOOK_CS201 | grep -o '"id":"[^"]*' | cut -d'"' -f4)

    log_success "图书目录服务测试完成"
    echo ""
}

# 函数：测试图书搜索功能
test_book_search() {
    log_info "=== 测试图书搜索功能 ==="

    # 1. 按作者搜索
    log_info "1. 按作者搜索 (A001)"
    SEARCH_BY_AUTHOR=$(curl -s -X GET "$CATALOG_URL/api/books/search?authorId=A001")
    echo "按作者搜索结果: $SEARCH_BY_AUTHOR"

    # 2. 按关键词搜索
    log_info "2. 按关键词搜索 (Computer)"
    SEARCH_BY_KEYWORD=$(curl -s -X GET "$CATALOG_URL/api/books/search?keyword=Computer")
    echo "按关键词搜索结果: $SEARCH_BY_KEYWORD"

    # 3. 按分类搜索
    log_info "3. 按分类搜索 (计算机科学)"
    SEARCH_BY_CATEGORY=$(curl -s -X GET "$CATALOG_URL/api/books/search?category=计算机科学")
    echo "按分类搜索结果: $SEARCH_BY_CATEGORY"

    # 4. 按ISBN查询
    log_info "4. 按ISBN查询"
    SEARCH_BY_ISBN=$(curl -s -X GET "$CATALOG_URL/api/books/isbn/978-7-111-12345-6")
    echo "按ISBN查询结果: $SEARCH_BY_ISBN"

    # 5. 获取可借阅图书
    log_info "5. 获取可借阅图书"
    AVAILABLE_BOOKS=$(curl -s -X GET "$CATALOG_URL/api/books/available")
    echo "可借阅图书: $AVAILABLE_BOOKS"

    log_success "图书搜索功能测试完成"
    echo ""
}

# 函数：测试图书更新和删除功能
test_book_update_delete() {
    log_info "=== 测试图书更新和删除功能 ==="

    # 1. 更新图书信息
    log_info "1. 更新图书信息"
    UPDATE_BOOK=$(curl -s -X PUT "$CATALOG_URL/api/books/$CS101_ID" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-12345-6",
            "title": "Introduction to Computer Science (Revised Edition)",
            "author": {
                "id": "A001",
                "name": "Professor Zhang (Updated)",
                "email": "zhang.updated@example.edu.cn"
            },
            "publisher": "机械工业出版社（修订版）",
            "publicationYear": 2024,
            "category": "计算机科学（修订）",
            "stock": 12,
            "available": 8
        }')
    echo "响应: $UPDATE_BOOK"

    # 2. 部分更新图书（更新可借阅数量）
    log_info "2. 部分更新图书（更新可借阅数量）"
    PARTIAL_UPDATE=$(curl -s -X PATCH "$CATALOG_URL/api/books/$CS101_ID" \
        -H "Content-Type: application/json" \
        -d '{
            "available": 5
        }')
    echo "响应: $PARTIAL_UPDATE"

    # 3. 删除图书
    log_info "3. 删除图书"
    DELETE_BOOK=$(curl -s -X DELETE "$CATALOG_URL/api/books/$CS201_ID")
    echo "响应: $DELETE_BOOK"

    # 4. 验证删除
    log_info "4. 验证删除的图书是否还存在"
    GET_DELETED=$(curl -s -X GET "$CATALOG_URL/api/books/$CS201_ID")
    echo "响应: $GET_DELETED"

    log_success "图书更新和删除功能测试完成"
    echo ""
}

# 函数：测试错误处理
test_error_handling() {
    log_info "=== 测试错误处理 ==="

    # 1. 测试重复ISBN
    log_info "1. 测试重复ISBN"
    DUPLICATE_ISBN=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-12345-6",
            "title": "Another Book with Same ISBN",
            "author": {
                "id": "A999",
                "name": "Test Author",
                "email": "test@example.edu.cn"
            },
            "publisher": "Test Publisher",
            "publicationYear": 2023,
            "category": "Test",
            "stock": 1,
            "available": 1
        }')
    echo "响应: $DUPLICATE_ISBN"

    # 2. 测试无效数据
    log_info "2. 测试无效数据（负库存）"
    INVALID_DATA=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-99999-9",
            "title": "Invalid Book",
            "author": {
                "id": "A999",
                "name": "Test Author",
                "email": "test@example.edu.cn"
            },
            "publisher": "Test Publisher",
            "publicationYear": 2023,
            "category": "Test",
            "stock": -1,
            "available": -1
        }')
    echo "响应: $INVALID_DATA"

    # 3. 测试不存在的图书
    log_info "3. 测试不存在的图书"
    NONEXISTENT_BOOK=$(curl -s -X GET "$CATALOG_URL/api/books/nonexistent-id")
    echo "响应: $NONEXISTENT_BOOK"

    # 4. 测试不存在的ISBN
    log_info "4. 测试不存在的ISBN"
    NONEXISTENT_ISBN=$(curl -s -X GET "$CATALOG_URL/api/books/isbn/000-0-000-00000-0")
    echo "响应: $NONEXISTENT_ISBN"

    log_success "错误处理测试完成"
    echo ""
}

# 函数：测试图书库存管理
test_inventory_management() {
    log_info "=== 测试图书库存管理 ==="

    # 1. 创建测试图书
    log_info "1. 创建测试图书"
    TEST_BOOK=$(curl -s -X POST "$CATALOG_URL/api/books" \
        -H "Content-Type: application/json" \
        -d '{
            "isbn": "978-7-111-88888-8",
            "title": "Inventory Test Book",
            "author": {
                "id": "A888",
                "name": "Inventory Author",
                "email": "inventory@example.edu.cn"
            },
            "publisher": "Inventory Publisher",
            "publicationYear": 2023,
            "category": "测试",
            "stock": 5,
            "available": 5
        }')
    echo "响应: $TEST_BOOK"
    
    TEST_BOOK_ID=$(echo $TEST_BOOK | grep -o '"id":"[^"]*' | cut -d'"' -f4)

    # 2. 模拟借阅（减少可借阅数量）
    log_info "2. 模拟借阅（减少可借阅数量）"
    for i in {1..3}; do
        BORROW_UPDATE=$(curl -s -X PATCH "$CATALOG_URL/api/books/$TEST_BOOK_ID" \
            -H "Content-Type: application/json" \
            -d "{
                \"available\": $((5 - i))
            }")
        echo "第$i次借阅后: $BORROW_UPDATE"
    done

    # 3. 模拟归还（增加可借阅数量）
    log_info "3. 模拟归还（增加可借阅数量）"
    RETURN_UPDATE=$(curl -s -X PATCH "$CATALOG_URL/api/books/$TEST_BOOK_ID" \
        -H "Content-Type: application/json" \
        -d '{
            "available": 4
        }')
    echo "归还后: $RETURN_UPDATE"

    # 4. 更新库存总数
    log_info "4. 更新库存总数"
    STOCK_UPDATE=$(curl -s -X PATCH "$CATALOG_URL/api/books/$TEST_BOOK_ID" \
        -H "Content-Type: application/json" \
        -d '{
            "stock": 8,
            "available": 7
        }')
    echo "库存更新后: $STOCK_UPDATE"

    log_success "图书库存管理测试完成"
    echo ""
}

# 函数：生成测试报告
generate_test_report() {
    log_info "=== 生成测试报告 ==="

    echo "📊 测试报告摘要"
    echo "-------------------"
    echo "✅ 图书目录服务测试完成"
    echo "✅ 图书搜索功能测试完成"
    echo "✅ 图书更新和删除功能测试完成"
    echo "✅ 错误处理测试完成"
    echo "✅ 图书库存管理测试完成"
    echo ""

    # 最终状态检查
    log_info "最终状态检查："
    echo "图书总数: $(curl -s -X GET "$CATALOG_URL/api/books" | grep -o '"id"' | wc -l)"
    echo "可借阅图书数量: $(curl -s -X GET "$CATALOG_URL/api/books/available" | grep -o '"id"' | wc -l)"

    echo ""
    log_success "所有测试执行完成！"
    echo "结束时间: $(date)"
}

# 主执行函数
main() {
    echo "开始执行图书管理微服务测试..."
    echo ""

    # 检查服务可用性
    check_service_availability

    # 执行各项测试
    test_catalog_service
    test_book_search
    test_book_update_delete
    test_error_handling
    test_inventory_management

    # 生成测试报告
    generate_test_report
}

# 执行主函数
main
