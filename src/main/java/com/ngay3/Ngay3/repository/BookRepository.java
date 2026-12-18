package com.ngay3.Ngay3.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ngay3.Ngay3.entity.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
	Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);
}
