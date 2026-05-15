create table if not exists departments (
    id bigint primary key auto_increment,
    name varchar(100) not null unique,
    location varchar(100) not null
);

create table if not exists employees (
    id bigint primary key auto_increment,
    first_name varchar(50) not null,
    last_name varchar(50) not null,
    email varchar(100) not null unique,
    phone varchar(20) not null,
    job_title varchar(100) not null,
    salary decimal(12, 2) not null,
    hire_date date not null,
    department_id bigint not null,
    constraint fk_employee_department foreign key (department_id) references departments(id)
);
