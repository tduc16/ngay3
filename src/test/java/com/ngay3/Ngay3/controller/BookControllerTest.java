package com.ngay3.Ngay3.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.UserRepository;
import com.ngay3.Ngay3.service.BookService;

@WebMvcTest(BookController.class)
class BookControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BookService bookService;

	@MockitoBean
	private UserRepository userRepository;

	@Test
	void testGetById_ThanhCong() throws Exception {
		Book book = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		when(bookService.getById(1L)).thenReturn(book);

		mockMvc.perform(get("/api/books/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Java Co Ban"))
				.andExpect(jsonPath("$.author").value("Nguyen Van A"));
	}

	@Test
	void testGetById_KhongTimThay_404() throws Exception {
		when(bookService.getById(99L)).thenThrow(new RuntimeException("Khong tim thay sach"));

		mockMvc.perform(get("/api/books/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	void testSearchByAuthor_PhanTrang_ThanhCong() throws Exception {
		Book book = new Book(1L, "Java Co Ban", "Nguyen Van A", 100.0);
		Page<Book> page = new PageImpl<>(List.of(book), PageRequest.of(0, 2), 1);

		when(bookService.findByAuthor(eq("Nguyen"), any(Pageable.class))).thenReturn(page);

		mockMvc.perform(get("/api/books/search")
						.param("author", "Nguyen")
						.param("page", "0")
						.param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Java Co Ban"))
				.andExpect(jsonPath("$.content[0].author").value("Nguyen Van A"))
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.totalPages").value(1));
	}
}
