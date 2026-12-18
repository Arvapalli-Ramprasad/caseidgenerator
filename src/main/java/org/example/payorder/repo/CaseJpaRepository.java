package org.example.payorder.repo;

import jakarta.persistence.LockModeType;
import org.example.payorder.entity.CaseDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;


//Why is it an interface?
//Spring Data JPA automatically provides the implementation at runtime,
//JpaRepository provides ready-made database operations.

@Repository
public interface CaseJpaRepository
        extends JpaRepository<CaseDetails, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CaseDetails c WHERE c.caseId = :caseId")
    Optional<CaseDetails> findByCaseIdForUpdate(
            @Param("caseId") String caseId
    );

}

