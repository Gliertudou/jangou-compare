package com.example.shop;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希生成器：为 sql/02-data.sql 生成默认账号的 BCrypt 哈希
 * 运行方式：mvn test -Dtest=PasswordHashGeneratorTest
 */
public class PasswordHashGeneratorTest {

    @Test
    void generateHashes() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String admin = encoder.encode("admin123");
        String user = encoder.encode("user123");
        String demo = encoder.encode("demo123");
        System.out.println();
        System.out.println("=========== BCrypt HASHES FOR data.sql ===========");
        System.out.println("admin/admin123 = " + admin);
        System.out.println("user/user123   = " + user);
        System.out.println("demo/demo123   = " + demo);
        System.out.println("==================================================");
        // 自校验
        org.junit.jupiter.api.Assertions.assertTrue(encoder.matches("admin123", admin));
        org.junit.jupiter.api.Assertions.assertTrue(encoder.matches("user123", user));
        org.junit.jupiter.api.Assertions.assertTrue(encoder.matches("demo123", demo));
    }
}
