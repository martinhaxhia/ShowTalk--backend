
INSERT INTO app_user (username, email, password_hash, role)
VALUES (
           'admin',
           'admin@viatech.eu',
           '$2a$10$cOGg7eN7ylyb1.Co1Nyw6Oox.t/kWtU6/NRtS5Gri2CuweUh638v2',
        --test1234
           'ADMIN'
       )
    ON CONFLICT (email) DO NOTHING;