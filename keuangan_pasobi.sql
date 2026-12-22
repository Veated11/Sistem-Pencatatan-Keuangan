-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `keuangan_pasobi`
--
CREATE DATABASE IF NOT EXISTS `keuangan_pasobi` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `keuangan_pasobi`;

-- --------------------------------------------------------

--
-- Table structure for table `biaya_produksi`
--

DROP TABLE IF EXISTS `biaya_produksi`;
CREATE TABLE `biaya_produksi` (
  `id` varchar(20) NOT NULL,
  `catatan` text DEFAULT NULL,
  `jenis_biaya` varchar(100) NOT NULL,
  `jumlah_unit` int(11) NOT NULL,
  `penanggung_jawab` varchar(100) NOT NULL,
  `tanggal` date NOT NULL,
  `total_biaya` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pembelian_bahan_baku`
--

DROP TABLE IF EXISTS `pembelian_bahan_baku`;
CREATE TABLE `pembelian_bahan_baku` (
  `id` varchar(20) NOT NULL,
  `harga_satuan` double NOT NULL,
  `jumlah` double NOT NULL,
  `keterangan` text DEFAULT NULL,
  `nama_bahan` varchar(150) NOT NULL,
  `satuan` varchar(30) NOT NULL,
  `stok_minimum` double DEFAULT NULL,
  `supplier` varchar(150) NOT NULL,
  `tanggal` date NOT NULL,
  `total_harga` double NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_pemasukan`
--

DROP TABLE IF EXISTS `transaksi_pemasukan`;
CREATE TABLE `transaksi_pemasukan` (
  `id` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `kategori` varchar(100) NOT NULL,
  `keterangan` text DEFAULT NULL,
  `metode_pembayaran` varchar(50) NOT NULL,
  `nominal` double NOT NULL,
  `sumber_pelanggan` varchar(150) NOT NULL,
  `tanggal` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_pengeluaran`
--

DROP TABLE IF EXISTS `transaksi_pengeluaran`;
CREATE TABLE `transaksi_pengeluaran` (
  `id` varchar(20) NOT NULL,
  `kategori` varchar(100) NOT NULL,
  `keterangan` text DEFAULT NULL,
  `metode_pembayaran` varchar(50) NOT NULL,
  `nominal` double NOT NULL,
  `penerima` varchar(150) NOT NULL,
  `tanggal` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(30) NOT NULL,
  `username` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `nama_lengkap`, `password_hash`, `role`, `username`) VALUES
(1, 'Pengelola IKM Pasobi', '$2a$10$Ck5dwnu7g/aiQNZp4YbdRessRNgPWDChKhQKsLrB3M/eZ.b.nmE8C', 'ADMIN', 'admin');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `biaya_produksi`
--
ALTER TABLE `biaya_produksi`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `pembelian_bahan_baku`
--
ALTER TABLE `pembelian_bahan_baku`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaksi_pemasukan`
--
ALTER TABLE `transaksi_pemasukan`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaksi_pengeluaran`
--
ALTER TABLE `transaksi_pengeluaran`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
