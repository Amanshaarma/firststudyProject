package com.tms.Main.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "lr_parties")
@Getter
@Setter
@NoArgsConstructor
public class LrParty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false, updatable = false)
    private Long companyId;

    @Column(name = "party_name", nullable = false, length = 150)
    private String partyName;

    @Column(columnDefinition = "text")
    private String address;

    @Column(name = "address_ln1")
    private String addressLn1;

    @Column(name = "address_ln2")
    private String addressLn2;

    @Column(name = "gst_no", length = 15)
    private String gstNo;

    @Column(length = 50)
    private String state;

    @Column(name = "contact_person", length = 100)
    private String contactPerson;

    @Column(name = "mobile_no", length = 15)
    private String mobileNo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
