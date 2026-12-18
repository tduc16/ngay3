package com.ngay3.Ngay3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.BookRepository;

@SpringBootTest
class BookBuggyServiceTest {

	@Autowired
	private BookBuggyService bookBuggyService;

	@Autowired
	private BookRepository bookRepository;

	@BeforeEach
	void setUp() {
		bookRepository.deleteAll();
	}

	@Test
	void testLoi1_TransactionalRollbackKhiLoi() {
		Book b1 = new Book(null, "Java Co Ban", "Nguyen Van A", 100.0);
		Book b2 = new Book(null, "Sach Loi", "Tran Van B", -50.0);

		assertThrows(RuntimeException.class, () -> {
			bookBuggyService.createTwoBooks(b1, b2);
		});

		// Neu co @Transactional thi b1 phai duoc rollback, DB con 0 ban ghi
		assertEquals(0, bookRepository.count());
	}

	@Test
	void testLoi2_SoSanhChuoiBangEquals() {
		Book book = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		String authorMoi = new String("Nguyen Van A");

		boolean ketQua = bookBuggyService.checkAuthor(book, authorMoi);

		assertEquals(true, ketQua);
	}

	@Test
	void testLoi3_KiemTraNullKhiKhongTimThay() {
		String title = bookBuggyService.getUpperTitle(999L);

		assertEquals("", title);
	}
}
