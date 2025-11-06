package com.example.book_store_management.repositories;

import com.example.book_store_management.entities.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPublisherRepository extends JpaRepository<Publisher, Long> {

    boolean existsByPublisherName(String publisherName);
}
