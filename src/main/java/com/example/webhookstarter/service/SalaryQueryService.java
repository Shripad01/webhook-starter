package com.example.webhookstarter.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class SalaryQueryService {

    private static final Logger logger = LoggerFactory.getLogger(SalaryQueryService.class);

    private final JdbcTemplate jdbcTemplate;

    public SalaryQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String getFinalQuery() {
        return """
                WITH EMP_SALARY AS (
                    SELECT
                        e.EMP_ID,
                        d.DEPARTMENT_ID,
                        d.DEPARTMENT_NAME,
                        (e.FIRST_NAME || ' ' || e.LAST_NAME) AS EMPLOYEE_NAME,
                        DATEDIFF('YEAR', e.DOB, CURRENT_DATE) AS AGE,
                        SUM(CASE WHEN EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1 THEN p.AMOUNT ELSE 0 END) AS TOTAL_SALARY
                    FROM EMPLOYEE e
                    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                    JOIN PAYMENTS p ON p.EMP_ID = e.EMP_ID
                    GROUP BY
                        e.EMP_ID,
                        d.DEPARTMENT_ID,
                        d.DEPARTMENT_NAME,
                        e.FIRST_NAME,
                        e.LAST_NAME,
                        e.DOB
                ), RANKED AS (
                    SELECT
                        EMP_ID,
                        DEPARTMENT_ID,
                        DEPARTMENT_NAME,
                        EMPLOYEE_NAME,
                        AGE,
                        TOTAL_SALARY,
                        ROW_NUMBER() OVER (PARTITION BY DEPARTMENT_ID ORDER BY TOTAL_SALARY DESC) AS RN
                    FROM EMP_SALARY
                )
                SELECT
                    DEPARTMENT_NAME,
                    TOTAL_SALARY AS SALARY,
                    EMPLOYEE_NAME,
                    AGE
                FROM RANKED
                WHERE RN = 1
                ORDER BY DEPARTMENT_NAME
                """;
    }

    public void executeAndLogResults() {
        String sql = getFinalQuery();
        jdbcTemplate.query(sql, rs -> {
            String departmentName = rs.getString("DEPARTMENT_NAME");
            BigDecimal salary = rs.getBigDecimal("SALARY");
            String employeeName = rs.getString("EMPLOYEE_NAME");
            int age = rs.getInt("AGE");

            logger.info("Department: {}, Salary: {}, Employee: {}, Age: {}",
                    departmentName, salary, employeeName, age);
        });
    }
}
