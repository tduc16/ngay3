package com.ngay3.Ngay3.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.BookRepository;

import jakarta.persistence.EntityManagerFactory;

/**
 * Demo tối thiểu cho Đề tài C (Buổi sáng Ngày 5):
 * Kiểm chứng cách hoạt động của Pageable, SQL sinh ra ở tầng DB,
 * và so sánh với phân trang in-memory.
 */
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.show-sql=true",
        "spring.jpa.properties.hibernate.format_sql=true",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
class PaginationDemoTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        for (int i = 1; i <= 10; i++) {
            bookRepository.save(new Book(null, "Book " + i, "Author " + (i % 3), i * 10.0));
        }
        bookRepository.flush();

        SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
        statistics = sessionFactory.getStatistics();
        statistics.clear();
    }

    @Test
    void demoDatabasePaginationWithPageable() {
        // Trang 1 (0-indexed -> thực chất là trang thứ 2), mỗi trang 3 phần tử, sắp xếp theo price tăng dần
        Pageable pageable = PageRequest.of(1, 3, Sort.by("price").ascending());

        Page<Book> page = bookRepository.findAll(pageable);

        // Kiểm tra kết quả dữ liệu trang 1 (phần tử thứ 4, 5, 6 -> giá 40, 50, 60)
        assertEquals(1, page.getNumber());
        assertEquals(3, page.getSize());
        assertEquals(3, page.getNumberOfElements());
        assertEquals(10, page.getTotalElements());
        assertEquals(4, page.getTotalPages()); // ceil(10 / 3) = 4
        assertTrue(page.hasPrevious());
        assertTrue(page.hasNext());
        assertEquals(40.0, page.getContent().get(0).getPrice());
        assertEquals(60.0, page.getContent().get(2).getPrice());

        // Kiểm tra số lượng câu SQL đã chạy:
        // 1 câu SELECT ... ORDER BY ... OFFSET ? ROWS FETCH FIRST ? ROWS ONLY
        // 1 câu SELECT count(...)
        long queryCount = statistics.getPrepareStatementCount();
        System.out.println("[DEMO DB PAGING] So cau SQL thuc thi = " + queryCount);
        assertEquals(2, queryCount);
    }

    @Test
    void demoInMemoryPaginationLoadsAllRows() {
        // Cách làm KHÔNG tối ưu: lấy hết toàn bộ bảng về RAM rồi mới cắt trang
        List<Book> allBooks = bookRepository.findAll(Sort.by("price").ascending());
        List<Book> page1InMemory = allBooks.subList(3, 6);

        assertEquals(10, allBooks.size()); // Đã tải cả 10 dòng vào JVM memory
        assertEquals(3, page1InMemory.size());
        assertEquals(40.0, page1InMemory.get(0).getPrice());

        long queryCount = statistics.getPrepareStatementCount();
        System.out.println("[DEMO IN-MEMORY] So dong tai ve RAM = " + allBooks.size() + ", SQL count = " + queryCount);
        assertEquals(1, queryCount);
    }

    @Test
    void demoOutOfRangePageReturnsEmptyContentSafely() {
        // Yêu cầu trang 99 vượt quá tổng số trang (4 trang)
        Pageable outOfRange = PageRequest.of(99, 3);
        Page<Book> page = bookRepository.findAll(outOfRange);

        assertTrue(page.getContent().isEmpty());
        assertEquals(10, page.getTotalElements());
        assertEquals(4, page.getTotalPages());
        assertFalse(page.hasNext());
        assertTrue(page.hasPrevious());
    }
}
