package com.example.webhookstarter.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SalaryQueryServiceTest {

    @Autowired
    private SalaryQueryService salaryQueryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void finalQueryReturnsHighestEarnersPerDepartment() {
        String sql = salaryQueryService.getFinalQuery();

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);

        assertThat(rows).hasSize(5);

        Map<String, ExpectedRow> expected = new HashMap<>();
        expected.put("Engineering", new ExpectedRow("Michael Smith", new BigDecimal("137281.00")));
        expected.put("Finance", new ExpectedRow("Sarah Johnson", new BigDecimal("72984.00")));
        expected.put("Sales", new ExpectedRow("Emily Brown", new BigDecimal("137734.00")));
        expected.put("Marketing", new ExpectedRow("David Jones", new BigDecimal("69871.00")));
        expected.put("HR", new ExpectedRow("Olivia Davis", new BigDecimal("207653.00")));

        for (Map<String, Object> row : rows) {
            String departmentName = (String) row.get("DEPARTMENT_NAME");
            String employeeName = (String) row.get("EMPLOYEE_NAME");
            BigDecimal salary = (BigDecimal) row.get("SALARY");

            assertThat(expected).containsKey(departmentName);
            ExpectedRow exp = expected.get(departmentName);

            assertThat(employeeName).isEqualTo(exp.employeeName);
            assertThat(salary).isEqualByComparingTo(exp.salary);
        }
    }

    private static class ExpectedRow {
        private final String employeeName;
        private final BigDecimal salary;

        private ExpectedRow(String employeeName, BigDecimal salary) {
            this.employeeName = employeeName;
            this.salary = salary;
        }
    }
}
