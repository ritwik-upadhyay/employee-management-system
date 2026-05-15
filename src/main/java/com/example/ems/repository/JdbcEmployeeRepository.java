package com.example.ems.repository;

import com.example.ems.model.Employee;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {

    private static final RowMapper<Employee> EMPLOYEE_ROW_MAPPER = (rs, rowNum) -> {
        Employee employee = new Employee();
        employee.setId(rs.getLong("id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setJobTitle(rs.getString("job_title"));
        employee.setSalary(rs.getBigDecimal("salary"));
        employee.setHireDate(rs.getDate("hire_date").toLocalDate());
        employee.setDepartmentId(rs.getLong("department_id"));
        employee.setDepartmentName(rs.getString("department_name"));
        return employee;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcEmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Employee> findAll() {
        String sql = """
                select e.id, e.first_name, e.last_name, e.email, e.phone, e.job_title, e.salary, e.hire_date,
                       e.department_id, d.name as department_name
                from employees e
                join departments d on d.id = e.department_id
                order by e.id
                """;
        return jdbcTemplate.query(sql, EMPLOYEE_ROW_MAPPER);
    }

    @Override
    public Optional<Employee> findById(Long id) {
        String sql = """
                select e.id, e.first_name, e.last_name, e.email, e.phone, e.job_title, e.salary, e.hire_date,
                       e.department_id, d.name as department_name
                from employees e
                join departments d on d.id = e.department_id
                where e.id = ?
                """;
        List<Employee> result = jdbcTemplate.query(sql, EMPLOYEE_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        String sql = """
                select e.id, e.first_name, e.last_name, e.email, e.phone, e.job_title, e.salary, e.hire_date,
                       e.department_id, d.name as department_name
                from employees e
                join departments d on d.id = e.department_id
                where lower(e.email) = lower(?)
                """;
        List<Employee> result = jdbcTemplate.query(sql, EMPLOYEE_ROW_MAPPER, email);
        return result.stream().findFirst();
    }

    @Override
    public List<Employee> findByDepartmentId(Long departmentId) {
        String sql = """
                select e.id, e.first_name, e.last_name, e.email, e.phone, e.job_title, e.salary, e.hire_date,
                       e.department_id, d.name as department_name
                from employees e
                join departments d on d.id = e.department_id
                where e.department_id = ?
                order by e.id
                """;
        return jdbcTemplate.query(sql, EMPLOYEE_ROW_MAPPER, departmentId);
    }

    @Override
    public Employee save(Employee employee) {
        String sql = """
                insert into employees(first_name, last_name, email, phone, job_title, salary, hire_date, department_id)
                values(?, ?, ?, ?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getEmail());
            ps.setString(4, employee.getPhone());
            ps.setString(5, employee.getJobTitle());
            ps.setBigDecimal(6, employee.getSalary());
            ps.setDate(7, Date.valueOf(employee.getHireDate()));
            ps.setLong(8, employee.getDepartmentId());
            return ps;
        }, keyHolder);
        employee.setId(keyHolder.getKeyAs(Long.class));
        return employee;
    }

    @Override
    public Employee update(Employee employee) {
        String sql = """
                update employees
                set first_name = ?, last_name = ?, email = ?, phone = ?, job_title = ?, salary = ?, hire_date = ?, department_id = ?
                where id = ?
                """;
        jdbcTemplate.update(sql,
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getJobTitle(),
                employee.getSalary(),
                Date.valueOf(employee.getHireDate()),
                employee.getDepartmentId(),
                employee.getId());
        return employee;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "delete from employees where id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "select count(*) from employees where id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
