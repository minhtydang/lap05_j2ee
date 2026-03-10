package com.example.lap05_j2ee.config;

import com.example.lap05_j2ee.model.Account;
import com.example.lap05_j2ee.model.Role;
import com.example.lap05_j2ee.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        // Luôn đảm bảo dữ liệu security tối thiểu tồn tại (tránh trường hợp DB đã có dữ liệu "rác"
        // khiến login luôn fail và bị redirect /login?error).
        Role adminRole = getOrCreateRole("ADMIN");
        Role userRole = getOrCreateRole("USER");

        upsertAccount("admin", "123456", Set.of(adminRole, userRole));
        upsertAccount("user", "123456", Set.of(userRole));

        System.out.println("=== Tài khoản mặc định (đã đảm bảo tồn tại) ===");
        System.out.println("Admin -> username: admin, password: 123456");
        System.out.println("User  -> username: user,  password: 123456");
    }

    private Role getOrCreateRole(String name) {
        Role existing = entityManager
                .createQuery("select r from Role r where r.name = :name", Role.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst()
                .orElse(null);

        if (existing != null) return existing;

        Role role = new Role();
        role.setName(name);
        entityManager.persist(role);
        entityManager.flush();
        return role;
    }

    private void upsertAccount(String username, String rawPassword, Set<Role> roles) {
        Account account = accountRepository.findByUsername(username).orElseGet(Account::new);
        account.setUsername(username);
        // Đặt lại password theo chuẩn hiện tại để đảm bảo login hoạt động
        account.setPassword(passwordEncoder.encode(rawPassword));
        account.setRoles(new HashSet<>(roles));
        accountRepository.save(account);
    }
}
