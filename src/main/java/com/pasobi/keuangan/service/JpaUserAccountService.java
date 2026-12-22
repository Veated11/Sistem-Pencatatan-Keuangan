package com.pasobi.keuangan.service;

import com.pasobi.keuangan.model.User;
import com.pasobi.keuangan.repository.UserRepository;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;
import javax.sql.DataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class JpaUserAccountService implements UserAccountService {

    private final UserRepository userRepository;
    private final DataSource dataSource;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public JpaUserAccountService(UserRepository userRepository, DataSource dataSource) {
        this.userRepository = userRepository;
        this.dataSource = dataSource;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User createUser(String username, String rawPassword, String namaLengkap, String role) {
        User user = new User(username.trim(), passwordEncoder.encode(rawPassword), namaLengkap.trim(), role);
        return userRepository.save(user);
    }

    @Override
    public User updateUser(Long id, String namaLengkap, String role, String newRawPasswordOrNull) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pengguna tidak ditemukan"));
        user.setNamaLengkap(namaLengkap.trim());
        user.setRole(role);
        if (newRawPasswordOrNull != null && !newRawPasswordOrNull.isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(newRawPasswordOrNull));
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
        resetUserAutoIncrement();
    }

    private void resetUserAutoIncrement() {
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE users AUTO_INCREMENT = 1");
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean usernameExists(String username) {
        return userRepository.findByUsername(username.trim()).isPresent();
    }
}
