package org.example.payorder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "CASE_DETAILS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseDetails {

    @Id
    @Column(name = "CASE_ID")
    private String caseId;

    @Column(name = "CASE_TYPE")
    private String caseType;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "CASE_STATUS")
    private String caseStatus;

    @Version
    @Column(name = "VERSION")
    private Integer version;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_DATE")
    private Date createdDate;
}
