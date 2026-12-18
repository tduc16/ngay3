package com.ngay3.Ngay3.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ngay3.Ngay3.entity.Book;
import com.ngay3.Ngay3.repository.BookRepository;

@Service
public class BookBuggyService {

	private final BookRepository bookRepository;

	public BookBuggyService(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	// Loi 1 (da sua): truoc day quen @Transactional nen khi b2 loi, b1 van bi luu trong DB
	@Transactional
	public void createTwoBooks(Book b1, Book b2) {
		bookRepository.save(b1);
		if (b2.getPrice() == null || b2.getPrice() < 0) {
			throw new RuntimeException("Gia sach 2 khong hop le");
		}
		bookRepository.save(b2);
	}

	// Loi 2 (da sua): truoc day so sanh chuoi bang == (book.getAuthor() == author)
	public boolean checkAuthor(Book book, String author) {
		if (book == null || book.getAuthor() == null) {
			return false;
		}
		return book.getAuthor().equals(author);
	}

	// Loi 3 (da sua): truoc day tra ve null khong kiem tra nen goi book.getTitle() bi NullPointerException
	public String getUpperTitle(Long id) {
		Book book = bookRepository.findById(id).orElse(null);
		if (book == null || book.getTitle() == null) {
			return "";
		}
		return book.getTitle().toUpperCase();
	}
}
