package com.tms.Main.Model;


import com.tms.Main.enumData.LrType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lr_book")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LrBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lr_id")
    private Long lrId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyProfiles company;

    @Column(name = "lr_date", nullable = false)
    private LocalDate lrDate;

    @Column(name = "lr_no", nullable = false, length = 100)
    private String lrNo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "lr_type", nullable = false, columnDefinition = "lr_type")
    private LrType lrType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_billing_id")
    private VehicleBilling vehicleBilling;

    @Column(name = "from_city")
    private String fromCity;

    @Column(name = "to_city")
    private String toCity;

    // Consignee
    @Column(name = "consignee_name")
    private String consigneeName;

    @Column(name = "consignee_address", columnDefinition = "text")
    private String consigneeAddress;

    @Column(name = "consignee_address_ln1")
    private String consigneeAddressLn1;

    @Column(name = "consignee_address_ln2")
    private String consigneeAddressLn2;

    @Column(name = "consignee_gst_no", length = 20)
    private String consigneeGstNo;

    // Consignor
    @Column(name = "consignor_name")
    private String consignorName;

    @Column(name = "consignor_address", columnDefinition = "text")
    private String consignorAddress;

    @Column(name = "consignor_address_ln1")
    private String consignorAddressLn1;

    @Column(name = "consignor_address_ln2")
    private String consignorAddressLn2;

    @Column(name = "consignor_gst_no", length = 20)
    private String consignorGstNo;

    // Weights
    @Column(name = "net_weight")
    private BigDecimal netWeight;

    @Column(name = "gross_weight")
    private BigDecimal grossWeight;

    @Column(name = "tare_weight")
    private BigDecimal tareWeight;

    // LrBook (import jakarta.persistence.Version is covered by jakarta.persistence.*)
    @Version
    private Long version;

    // Audit
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "lrBook", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LrMaterials> materials = new ArrayList<>();

    public void addMaterial(LrMaterials material) {
        materials.add(material);
        material.setLrBook(this);
    }

    @OneToMany(mappedBy = "lrBook", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LrEwayBills> ewayBills = new ArrayList<>();

    public void addEwayBill(LrEwayBills ewayBill){
        ewayBills.add(ewayBill);
        ewayBill.setLrBook(this);
    }

    @OneToMany(mappedBy = "lrBook", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LrInvoices> invoices = new ArrayList<>();

    public void addInvoice(LrInvoices invoice) {
        invoices.add(invoice);
        invoice.setLrBook(this);
    }
}