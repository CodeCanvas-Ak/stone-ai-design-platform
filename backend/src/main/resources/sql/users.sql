INSERT INTO users (id, account, password, email, role, create_time, update_time)
VALUES (100, 'superuser', '$2a$10$q7JdGzeqwUoywSE9qUap6.GajOLylvOJl.VzrajzTadz/fbjcIdWa', 'superuser@example.com', 5, NOW(), NOW())
ON CONFLICT (account) DO NOTHING;
