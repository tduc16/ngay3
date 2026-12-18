package com.ngay3.Ngay3.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class   xBookServiceTest {

	@Mock
	private BookRepository bookRepository;

	@InjectMocks
	private BookService bookService;

	@Test
	void testGetAll() {
		Book b1 = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		Book b2 = new Book(2L, "Spring Boot", "Tran Van B", 150.0);
		when(bookRepository.findAll()).thenReturn(List.of(b1, b2));

		List<Book> result = bookService.getAll();

		assertEquals(2, result.size());
		assertEquals("Java Co Ban", result.get(0).getTitle());
	}

	@Test
	void testGetById_ThanhCong() {
		Book book = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

		Book result = bookService.getById(1L);

		assertEquals("Java Co Ban", result.getTitle());
		assertEquals(100.0, result.getPrice());
	}

	@Test
	void testGetById_KhongTimThay() {
		when(bookRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(RuntimeException.class, () -> {
			bookService.getById(99L);
		});
	}

	@Test
	void testCreate_ThanhCong() {
		Book book = new Book(1L, "Lap Trinh Web", "Le Van C", 120.0);
		when(bookRepository.save(book)).thenReturn(book);

		Book result = bookService.create(book);

		assertEquals("Lap Trinh Web", result.getTitle());
		assertEquals("Le Van C", result.getAuthor());
	}

	@Test
	void testCreate_GiaAm() {
		Book book = new Book(1L, "Sach Loi", "Le Van C", -50.0);

		assertThrows(RuntimeException.class, () -> {
			bookService.create(book);
		});
	}

	@Test
	void testFindByAuthor_ThanhCong() {
		Pageable pageable = PageRequest.of(0, 2);
		Book b1 = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		Book b2 = new Book(2L, "Java Nang Cao", "Nguyen Van A", 150.0);
		Page<Book> mockPage = new PageImpl<>(List.of(b1, b2), pageable, 2);

		when(bookRepository.findByAuthorContainingIgnoreCase("Nguyen", pageable)).thenReturn(mockPage);

		Page<Book> result = bookService.findByAuthor("  Nguyen  ", pageable);

		assertEquals(2, result.getContent().size());
		assertEquals(2, result.getTotalElements());
		assertEquals("Java Co Ban", result.getContent().get(0).getTitle());
	}

	@Test
	void testFindByAuthor_AuthorRong_TraVeTatCa() {
		Pageable pageable = PageRequest.of(0, 5);
		Book b1 = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		Page<Book> mockPage = new PageImpl<>(List.of(b1), pageable, 1);

		when(bookRepository.findAll(pageable)).thenReturn(mockPage);

		Page<Book> result = bookService.findByAuthor("   ", pageable);

		assertEquals(1, result.getTotalElements());
		assertEquals("Java Co Ban", result.getContent().get(0).getTitle());
	}
}
