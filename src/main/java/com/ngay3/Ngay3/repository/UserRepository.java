package com.ngay3.Ngay3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ngay3.Ngay3.entity.User;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
