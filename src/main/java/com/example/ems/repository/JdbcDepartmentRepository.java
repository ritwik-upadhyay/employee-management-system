package com.example.ems.repository;

import com.example.ems.model.Department;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDepartmentRepository implements DepartmentRepository {

    private static final RowMapper<Department> DEPARTMENT_ROW_MAPPER = (rs, rowNum) ->
            new Department(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("location")
            );

    private final JdbcTemplate jdbcTemplate;

    public JdbcDepartmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Department> findAll() {
        String sql = "select id, name, location from departments order by name";
        return jdbcTemplate.query(sql, DEPARTMENT_ROW_MAPPER);
    }

    @Override
    public Optional<Department> findById(Long id) {
        String sql = "select id, name, location from departments where id = ?";
        List<Department> result = jdbcTemplate.query(sql, DEPARTMENT_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public Optional<Department> findByName(String name) {
        String sql = "select id, name, location from departments where lower(name) = lower(?)";
        List<Department> result = jdbcTemplate.query(sql, DEPARTMENT_ROW_MAPPER, name);
        return result.stream().findFirst();
    }

    @Override
    public Department save(Department department) {
        String sql = "insert into departments(name, location) values(?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, department.getName());
            ps.setString(2, department.getLocation());
            return ps;
        }, keyHolder);
        department.setId(keyHolder.getKeyAs(Long.class));
        return department;
    }

    @Override
    public Department update(Department department) {
        String sql = "update departments set name = ?, location = ? where id = ?";
        jdbcTemplate.update(sql, department.getName(), department.getLocation(), department.getId());
        return department;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "delete from departments where id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public boolean existsById(Long id) {
        String sql = "select count(*) from departments where id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
