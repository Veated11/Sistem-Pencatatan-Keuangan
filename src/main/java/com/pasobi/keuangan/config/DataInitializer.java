package com.pasobi.keuangan.config;

import com.pasobi.keuangan.model.User;
import com.pasobi.keuangan.repository.UserRepository;
import com.pasobi.keuangan.service.AuthService;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final DataSource dataSource;

    public DataInitializer(UserRepository userRepository,
                           AuthService authService,
                           DataSource dataSource) {
        this.userRepository = userRepository;
        this.authService = authService;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        migrasiSkemaLama();

        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(new User(
                    "admin",
                    authService.encodePassword("pasobi123"),
                    "Pengelola IKM Pasobi",
                    "ADMIN"
            ));
        }
    }

    /**
     * Database lama (sebelum kolom "Produk/Batch Produksi" dihapus dari aplikasi) masih punya
     * kolom nama_produk_batch dengan constraint NOT NULL tanpa nilai bawaan. Karena aplikasi
     * sekarang tidak lagi mengisi kolom itu, data baru gagal disimpan di database lama tersebut.
     * Migrasi ini membuat kolom itu boleh kosong (nullable) jika masih ada, tanpa mengubah apa pun
     * di database yang sudah bersih / baru.
     */
    private void migrasiSkemaLama() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            boolean kolomAda;
            try (ResultSet rs = meta.getColumns(null, null, "biaya_produksi", "nama_produk_batch")) {
                kolomAda = rs.next();
            }
            if (kolomAda) {
                try (Statement st = conn.createStatement()) {
                    st.execute("ALTER TABLE biaya_produksi MODIFY COLUMN nama_produk_batch VARCHAR(150) NULL DEFAULT NULL");
                }
            }
        } catch (Exception ignored) {
            // Migrasi bersifat opsional: jika gagal (mis. kolom sudah tidak ada atau tanpa izin DDL), diabaikan saja.
        }
    }
}