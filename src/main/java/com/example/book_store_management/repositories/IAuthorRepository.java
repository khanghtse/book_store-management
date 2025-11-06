package com.example.book_store_management.repositories;

import com.example.book_store_management.entities.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IAuthorRepository extends JpaRepository<Author, Long> {

    boolean existsByAuthorName(String authorName);
}
