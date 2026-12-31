package com.tms.Main.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lr_eway_bills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LrEwayBills {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eway_bill_id")
    private Long ewayBillId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lr_id", nullable = false)
    private LrBook lrBook;

    @Column(name = "bill_no", length = 100)
    private String billNo;

    @Column(name = "bill_date")
    private LocalDate billDate;

    @Column(name = "bill_valid_upto")
    private LocalDate billValidUpto;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}