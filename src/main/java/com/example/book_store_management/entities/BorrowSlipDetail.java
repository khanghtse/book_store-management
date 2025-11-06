package com.example.book_store_management.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrow_slips")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowSlipDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "return_date", nullable = true)
    private LocalDateTime returnDate;

    @Column(name = "fine_amount", nullable = true)
    private Double fineAmount = 0.0;

    @ManyToOne
    @JoinColumn(name = "borrow_slip_id", nullable = false)
    private BorrowSlip borrowSlip;

    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
}
