package com.tombstone.backend.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserMapper userMapper;
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        // Run migration for design template
        try {
            jdbcTemplate.execute("ALTER TABLE design ADD COLUMN IF NOT EXISTS is_template BOOLEAN DEFAULT FALSE");
            log.info("Migration: Added is_template column to design table");
        } catch (Exception e) {
            log.warn("Migration failed (maybe column exists): {}", e.getMessage());
        }

        // Check if superuser exists
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 5));
        if (count == 0) {
            log.info("Seeding default superuser...");
            User superuser = new User();
            superuser.setAccount("superuser");
            superuser.setPassword(encoder.encode("superuser123")); // Default password
            superuser.setRole(5);
            superuser.setEmail("superuser@tombstone.com");
            superuser.setPhone("13800000000");
            userMapper.insert(superuser);
            log.info("Superuser created: superuser / superuser123");
        } else {
            log.info("Superuser already exists. Resetting password...");
            User superuser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getRole, 5));
            if (superuser != null) {
                superuser.setPassword(encoder.encode("superuser123"));
                userMapper.updateById(superuser);
                log.info("Superuser password reset to: superuser123");
            }
        }
    }
}
