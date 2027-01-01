create database project7;
create schema if not exists user_data;

-- ROLE_USER must already exist in roles_info, or every registration fails with your IllegalStateException
INSERT INTO user_data.roles_info (role_name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');

select * from user_data.users_info;
select * from user_data.roles_info;
select * from user_data.user_roles_join_table;