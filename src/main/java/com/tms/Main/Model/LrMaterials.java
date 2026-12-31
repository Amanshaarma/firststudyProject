package com.tms.Main.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lr_materials")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LrMaterials {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Long materialId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lr_id", nullable = false)
    private LrBook lrBook;

    @Column(name = "package_type", length = 100)
    private String packageType;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "total_package")
    private Integer totalPackage;

    @Column(name = "net_weight")
    private BigDecimal netWeight;

    @Column(name = "gross_weight")
    private BigDecimal grossWeight;

    @Column(name = "amount")
    private BigDecimal amount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}