insert into departments(name, location)
select * from (
    select 'Engineering', 'Bengaluru'
) as tmp
where not exists (
    select 1 from departments where name = 'Engineering'
);

insert into departments(name, location)
select * from (
    select 'Human Resources', 'Pune'
) as tmp
where not exists (
    select 1 from departments where name = 'Human Resources'
);

insert into departments(name, location)
select * from (
    select 'Finance', 'Mumbai'
) as tmp
where not exists (
    select 1 from departments where name = 'Finance'
);

insert into employees(first_name, last_name, email, phone, job_title, salary, hire_date, department_id)
select * from (
    select 'Aarav', 'Sharma', 'aarav.sharma@ems.com', '+91 9876543210', 'Software Engineer', 85000.00, '2024-01-15',
           (select id from departments where name = 'Engineering')
) as tmp
where not exists (
    select 1 from employees where email = 'aarav.sharma@ems.com'
);

insert into employees(first_name, last_name, email, phone, job_title, salary, hire_date, department_id)
select * from (
    select 'Ishita', 'Mehta', 'ishita.mehta@ems.com', '+91 9988776655', 'HR Manager', 78000.00, '2023-09-10',
           (select id from departments where name = 'Human Resources')
) as tmp
where not exists (
    select 1 from employees where email = 'ishita.mehta@ems.com'
);
