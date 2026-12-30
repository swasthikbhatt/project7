create database project7;
create schema user_data;

-- ROLE_USER must already exist in roles_info, or every registration fails with your IllegalStateException
INSERT INTO user_data.roles_info (role_name) VALUES ('ROLE_USER'), ('ROLE_ADMIN');