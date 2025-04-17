--insert into my_users(username,password) values('kko','$2a$12$H93RlgCA8b2d.UA4mPH93umJIVHwhQ.vT48HSICiv/D6u85tv3b0u'),('gokul','gokul@gmail.com');


-- Insert predefined roles (IDs will be auto-generated)
INSERT INTO roles (name) VALUES ('ROLE_USER');
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');

-- Insert users (IDs will be auto-generated, passwords should be encoded)
INSERT INTO my_users (username, password, email) 
VALUES ('kko', '$2a$12$4SxOV5F9wPMY/JCZ5HRO7ODG7uUPoTOl1PfSy/tw1YHdHO4c8Ni32', 'john@example.com');

INSERT INTO my_users (username, password, email) 
VALUES ('admin', '$2a$12$t5.coiSU/4hOBbkANu70Ie9C2aoCO3dLr4rRzusnuIqTrmrFbITru', 'admin@example.com');

-- Assign roles to users
-- Since IDs are auto-generated, retrieve them dynamically

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM my_users u, roles r WHERE u.username = 'kko' AND r.name = 'ROLE_USER';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM my_users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';
