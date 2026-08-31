INSERT INTO status (name) VALUES ('Unverified');
INSERT INTO status (name) VALUES ('Verified');
INSERT INTO status (name) VALUES ('Processing');
INSERT INTO status (name) VALUES ('Finished');
INSERT INTO status (name) VALUES ('Cancelled');
INSERT INTO role (name) VALUES ('ROLE_SUPERADMIN');
INSERT INTO role (name) VALUES ('ROLE_ADMIN');
INSERT INTO role (name) VALUES ('ROLE_MANAGER');
INSERT INTO role (name) VALUES ('ROLE_OPERATOR');
INSERT INTO role (name) VALUES ('ROLE_CITIZEN');
INSERT INTO `role` (`id_role`, `name`) 
VALUES (1, 'ROLE_SUPERADMIN')
ON DUPLICATE KEY UPDATE `name`='ROLE_SUPERADMIN';

-- 2. Insertamos el usuario Superadmin 
-- (Contraseña por defecto: 123456)
INSERT INTO `user` (`name`, `email`, `password`, `active`, `blocked`, `id_role`, `activation_token`)
VALUES (
    'Super Administrador', 
    'super@cantillana.es', 
    '$2a$10$e0Mqo63FR5GZp5R.m3BvvePj62rFm6Y8Oq0C2Kq3bC62i2hX9M7mC', -- Hash BCrypt de '123456'
    1, -- active = true (cuenta activada)
    0, -- blocked = false (cuenta sin bloquear)
    1, -- id_role que apunta a ROLE_SUPERADMIN
    NULL
);




