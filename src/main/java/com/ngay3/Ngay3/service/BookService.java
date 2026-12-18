package com.ngay3.Ngay3.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.BookRepository;

@Service
public class BookService {

	private final BookRepository bookRepository;

	public BookService(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	public List<Book> getAll() {
		return bookRepository.findAll();
	}

	public Page<Book> findByAuthor(String author, Pageable pageable) {
		if (author == null || author.isBlank()) {
			return bookRepository.findAll(pageable);
		}
		return bookRepository.findByAuthorContainingIgnoreCase(author.trim(), pageable);
	}

	public Book getById(Long id) {
		return bookRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Khong tim thay sach"));
	}

	public Book create(Book book) {
		if (book.getPrice() == null || book.getPrice() < 0) {
			throw new RuntimeException("Gia sach khong hop le");
		}
		return bookRepository.save(book);
	}

	public Book update(Long id, Book newData) {
		Book book = bookRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Khong tim thay sach"));
		book.setTitle(newData.getTitle());
		book.setAuthor(newData.getAuthor());
		book.setPrice(newData.getPrice());
		return bookRepository.save(book);
	}

	public boolean delete(Long id) {
		if (!bookRepository.existsById(id)) {
			return false;
		}
		bookRepository.deleteById(id);
		return true;
	}
}
