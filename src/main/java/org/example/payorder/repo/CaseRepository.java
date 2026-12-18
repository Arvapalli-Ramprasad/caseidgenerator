package org.example.payorder.repo;

import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;

@Repository
public class CaseRepository {

    private final JdbcTemplate jdbcTemplate;

    public CaseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String generateCaseId(String sequenceName) {

        return jdbcTemplate.execute(
                (Connection con) -> {
                    CallableStatement cs = con.prepareCall(
                            "{ call GENERATE_CASE_ID(?, ?) }"
                    );

                    cs.setString(1, sequenceName);
                    cs.registerOutParameter(2, Types.VARCHAR);

                    return cs;
                },
                (CallableStatementCallback<String>) cs -> {
                    cs.execute();
                    return cs.getString(2);
                }
        );
    }

    public void saveCase(String caseId,
                         String caseType,
                         String customerName) {

        jdbcTemplate.update(
                "INSERT INTO CASE_DETAILS " +
                        "(CASE_ID, CASE_TYPE, CUSTOMER_NAME) " +
                        "VALUES (?, ?, ?)",
                caseId, caseType, customerName
        );
    }
}



//CREATE OR REPLACE PROCEDURE GENERATE_CASE_ID(
//        P_SEQUENCE_NAME IN VARCHAR2,
//        P_CASE_ID OUT VARCHAR2
//)
//IS
//V_FORMAT VARCHAR2(50);
//V_LAST_DIGIT NUMBER;
//BEGIN
//
//UPDATE CASE_SEQUENCE_CONFIG
//SET LAST_DIGIT = LAST_DIGIT + 1
//WHERE SEQUENCE_NAME = P_SEQUENCE_NAME
//RETURNING LAST_DIGIT INTO V_LAST_DIGIT;
//
//IF SQL%ROWCOUNT = 0 THEN
//RAISE_APPLICATION_ERROR(-20001, 'Sequence not found');
//END IF;
//
//SELECT FORMAT
//INTO V_FORMAT
//FROM CASE_SEQUENCE_CONFIG
//WHERE SEQUENCE_NAME = P_SEQUENCE_NAME;
//
//P_CASE_ID := V_FORMAT || LPAD(V_LAST_DIGIT, 6, '0');
//
//END;
///
//explain what actually this procedure is doing