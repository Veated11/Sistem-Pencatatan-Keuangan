package com.pasobi.keuangan.service;

import com.pasobi.keuangan.model.User;
import java.util.List;

/** Mengelola akun pengguna (Admin/Staff) aplikasi Keuangan Pasobi. */
public interface UserAccountService {

    List<User> getAllUsers();

    User createUser(String username, String rawPassword, String namaLengkap, String role);

    User updateUser(Long id, String namaLengkap, String role, String newRawPasswordOrNull);

    void deleteUser(Long id);

    boolean usernameExists(String username);
}
