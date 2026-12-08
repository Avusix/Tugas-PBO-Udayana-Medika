-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 30 Nov 2026 pada 22.37
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `udayana_medika`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `akun`
--

CREATE TABLE `akun` (
  `akun_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('admin','dokter','pasien') NOT NULL,
  `dibuat_pada` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `akun`
--

INSERT INTO `akun` (`akun_id`, `username`, `password`, `role`, `dibuat_pada`) VALUES
(1, 'admin', '12345678', 'admin', '2026-11-30 21:31:05'),
(2, 'dr_tusta', '12345678', 'dokter', '2026-11-30 21:31:05'),
(3, 'dr_bima', '12345678', 'dokter', '2026-11-30 21:31:05'),
(4, 'bidan_sari', '12345678', 'dokter', '2026-11-30 21:31:05'),
(5, '2508561094', '12345678', 'pasien', '2026-11-30 21:31:05'),
(6, '2508561095', '12345678', 'pasien', '2026-11-30 21:31:05');

-- --------------------------------------------------------

--
-- Struktur dari tabel `alergi_pasien`
--

CREATE TABLE `alergi_pasien` (
  `alergi_id` int(11) NOT NULL,
  `pasien_id` int(11) NOT NULL,
  `jenis_alergi` varchar(50) NOT NULL,
  `nama_alergen` varchar(100) NOT NULL,
  `reaksi` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `alergi_pasien`
--

INSERT INTO `alergi_pasien` (`alergi_id`, `pasien_id`, `jenis_alergi`, `nama_alergen`, `reaksi`) VALUES
(1, 1, 'Obat', 'Amoxicillin', 'Ruam kulit dan gatal');

-- --------------------------------------------------------

--
-- Struktur dari tabel `dokter`
--

CREATE TABLE `dokter` (
  `dokter_id` int(11) NOT NULL,
  `akun_id` int(11) DEFAULT NULL,
  `poli_id` int(11) DEFAULT NULL,
  `nama_dokter` varchar(100) NOT NULL,
  `spesialisasi` varchar(100) DEFAULT NULL,
  `no_str` varchar(50) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `kuota_harian` int(11) NOT NULL DEFAULT 25
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `dokter`
--

INSERT INTO `dokter` (`dokter_id`, `akun_id`, `poli_id`, `nama_dokter`, `spesialisasi`, `no_str`, `no_hp`, `kuota_harian`) VALUES
(1, 2, 1, 'dr. Made Surya Tustanaya, Sp.PD', 'Dokter Umum', 'STR-UM-001', '081234567890', 30),
(2, 3, 2, 'dr. Kadek Bima Putra', 'Dokter Gigi', 'STR-GG-002', '081234567891', 15),
(3, 4, 3, 'Bidan Ni Luh Putu Sari, S.Tr.Keb', 'Bidan KIA/KB & Imunisasi', 'STR-KIA-003', '081234567892', 20);

-- --------------------------------------------------------

--
-- Struktur dari tabel `kunjungan`
--

CREATE TABLE `kunjungan` (
  `kunjungan_id` int(11) NOT NULL,
  `pasien_id` int(11) NOT NULL,
  `dokter_id` int(11) NOT NULL,
  `poli_id` int(11) NOT NULL,
  `tgl_kunjungan` date NOT NULL,
  `no_antrean` varchar(10) NOT NULL,
  `urutan` int(11) NOT NULL,
  `jam_datang` time DEFAULT NULL,
  `jenis_daftar` enum('mandiri','walk_in') DEFAULT 'mandiri',
  `didaftarkan_oleh` int(11) DEFAULT NULL,
  `penjamin` varchar(20) DEFAULT 'ktm',
  `status` enum('menunggu','diperiksa','selesai','dilewati','batal') DEFAULT 'menunggu'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kunjungan`
--

INSERT INTO `kunjungan` (`kunjungan_id`, `pasien_id`, `dokter_id`, `poli_id`, `tgl_kunjungan`, `no_antrean`, `urutan`, `jam_datang`, `jenis_daftar`, `didaftarkan_oleh`, `penjamin`, `status`) VALUES
(1, 1, 1, 1, '2026-12-01', 'UM-001', 1, '08:15:00', 'mandiri', 5, 'ktm', 'selesai'),
(2, 2, 1, 1, '2026-12-01', 'UM-002', 2, '08:30:00', 'walk_in', 1, 'ktm', 'menunggu');

-- --------------------------------------------------------

--
-- Struktur dari tabel `obat`
--

CREATE TABLE `obat` (
  `obat_id` int(11) NOT NULL,
  `nama_obat` varchar(100) NOT NULL,
  `satuan` varchar(20) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `stok_minimum` int(11) NOT NULL DEFAULT 10,
  `harga` decimal(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `obat`
--

INSERT INTO `obat` (`obat_id`, `nama_obat`, `satuan`, `stok`, `stok_minimum`, `harga`) VALUES
(1, 'Paracetamol 500mg', 'Strip', 50, 10, 5000.00),
(2, 'Amoxicillin 500mg', 'Strip', 8, 10, 12000.00),
(3, 'Asam Mefenamat 500mg', 'Strip', 6, 10, 10000.00),
(4, 'Vitamin C 500mg', 'Botol', 25, 10, 25000.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pasien`
--

CREATE TABLE `pasien` (
  `pasien_id` int(11) NOT NULL,
  `akun_id` int(11) DEFAULT NULL,
  `nik` varchar(20) DEFAULT NULL,
  `nim_nip` varchar(30) DEFAULT NULL,
  `no_bpjs` varchar(20) DEFAULT NULL,
  `nama` varchar(100) NOT NULL,
  `jk` enum('L','P') NOT NULL,
  `tgl_lahir` date DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `kategori` varchar(30) DEFAULT 'Mahasiswa',
  `riwayat_alergi` text DEFAULT NULL,
  `dibuat_pada` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pasien`
--

INSERT INTO `pasien` (`pasien_id`, `akun_id`, `nik`, `nim_nip`, `no_bpjs`, `nama`, `jk`, `tgl_lahir`, `alamat`, `no_hp`, `kategori`, `riwayat_alergi`, `dibuat_pada`) VALUES
(1, 5, '5171015005060001', '2508561094', '0001234567891', 'Fairuzia Iftikhar Rahimanita', 'P', '2006-05-10', 'Jimbaran, Badung', '081234567801', 'Mahasiswa', 'Amoxicillin', '2026-11-30 21:31:05'),
(2, 6, '5171015508060002', '2508561095', '0001234567892', 'Ni Putu Agneta Artamevia', 'P', '2006-08-15', 'Denpasar Selatan', '081234567802', 'Mahasiswa', 'Tidak ada', '2026-11-30 21:31:05');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pemeriksaan`
--

CREATE TABLE `pemeriksaan` (
  `pemeriksaan_id` int(11) NOT NULL,
  `kunjungan_id` int(11) NOT NULL,
  `keluhan` text DEFAULT NULL,
  `tekanan_darah` varchar(20) DEFAULT NULL,
  `suhu_tubuh` decimal(4,1) DEFAULT NULL,
  `diagnosa` text DEFAULT NULL,
  `tindakan` text DEFAULT NULL,
  `catatan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pemeriksaan`
--

INSERT INTO `pemeriksaan` (`pemeriksaan_id`, `kunjungan_id`, `keluhan`, `tekanan_darah`, `suhu_tubuh`, `diagnosa`, `tindakan`, `catatan`) VALUES
(1, 1, 'Demam dan sakit kepala sejak kemarin malam', '110/70', 37.8, 'Common Cold (ISPA Ringan)', 'Pemberian obat penurun panas', 'Istirahat cukup 2 hari');

-- --------------------------------------------------------

--
-- Struktur dari tabel `poli`
--

CREATE TABLE `poli` (
  `poli_id` int(11) NOT NULL,
  `kode_poli` varchar(5) NOT NULL,
  `nama_poli` varchar(100) NOT NULL,
  `kuota_harian` int(11) NOT NULL DEFAULT 25
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `poli`
--

INSERT INTO `poli` (`poli_id`, `kode_poli`, `nama_poli`, `kuota_harian`) VALUES
(1, 'UM', 'Poli Umum', 30),
(2, 'GG', 'Poli Gigi', 15),
(3, 'KIA', 'ANC/KIA/KB dan Imunisasi', 20);

-- --------------------------------------------------------

--
-- Struktur dari tabel `resep_obat`
--

CREATE TABLE `resep_obat` (
  `resep_id` int(11) NOT NULL,
  `pemeriksaan_id` int(11) NOT NULL,
  `obat_id` int(11) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `dosis` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `resep_obat`
--

INSERT INTO `resep_obat` (`resep_id`, `pemeriksaan_id`, `obat_id`, `jumlah`, `dosis`) VALUES
(1, 1, 1, 1, '3 x 1 tablet sesudah makan'),
(2, 1, 4, 1, '1 x 1 tablet sesudah makan');

-- --------------------------------------------------------

--
-- Struktur dari tabel `rujukan`
--

CREATE TABLE `rujukan` (
  `rujukan_id` int(11) NOT NULL,
  `pemeriksaan_id` int(11) NOT NULL,
  `faskes_tujuan` varchar(100) NOT NULL,
  `alasan_rujukan` text DEFAULT NULL,
  `tgl_rujukan` date DEFAULT curdate()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `rujukan`
--

INSERT INTO `rujukan` (`rujukan_id`, `pemeriksaan_id`, `faskes_tujuan`, `alasan_rujukan`, `tgl_rujukan`) VALUES
(1, 1, 'RSUP Prof. Dr. I.G.N.G. Ngoerah', 'Pemeriksaan lanjutan laboratorium darah lengkap', '2026-12-01');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `akun`
--
ALTER TABLE `akun`
  ADD PRIMARY KEY (`akun_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indeks untuk tabel `alergi_pasien`
--
ALTER TABLE `alergi_pasien`
  ADD PRIMARY KEY (`alergi_id`),
  ADD KEY `pasien_id` (`pasien_id`);

--
-- Indeks untuk tabel `dokter`
--
ALTER TABLE `dokter`
  ADD PRIMARY KEY (`dokter_id`),
  ADD KEY `akun_id` (`akun_id`),
  ADD KEY `poli_id` (`poli_id`);

--
-- Indeks untuk tabel `kunjungan`
--
ALTER TABLE `kunjungan`
  ADD PRIMARY KEY (`kunjungan_id`),
  ADD KEY `pasien_id` (`pasien_id`),
  ADD KEY `dokter_id` (`dokter_id`),
  ADD KEY `poli_id` (`poli_id`),
  ADD KEY `didaftarkan_oleh` (`didaftarkan_oleh`);

--
-- Indeks untuk tabel `obat`
--
ALTER TABLE `obat`
  ADD PRIMARY KEY (`obat_id`);

--
-- Indeks untuk tabel `pasien`
--
ALTER TABLE `pasien`
  ADD PRIMARY KEY (`pasien_id`),
  ADD KEY `akun_id` (`akun_id`);

--
-- Indeks untuk tabel `pemeriksaan`
--
ALTER TABLE `pemeriksaan`
  ADD PRIMARY KEY (`pemeriksaan_id`),
  ADD KEY `kunjungan_id` (`kunjungan_id`);

--
-- Indeks untuk tabel `poli`
--
ALTER TABLE `poli`
  ADD PRIMARY KEY (`poli_id`);

--
-- Indeks untuk tabel `resep_obat`
--
ALTER TABLE `resep_obat`
  ADD PRIMARY KEY (`resep_id`),
  ADD KEY `pemeriksaan_id` (`pemeriksaan_id`),
  ADD KEY `obat_id` (`obat_id`);

--
-- Indeks untuk tabel `rujukan`
--
ALTER TABLE `rujukan`
  ADD PRIMARY KEY (`rujukan_id`),
  ADD KEY `pemeriksaan_id` (`pemeriksaan_id`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `akun`
--
ALTER TABLE `akun`
  MODIFY `akun_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `alergi_pasien`
--
ALTER TABLE `alergi_pasien`
  MODIFY `alergi_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `dokter`
--
ALTER TABLE `dokter`
  MODIFY `dokter_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `kunjungan`
--
ALTER TABLE `kunjungan`
  MODIFY `kunjungan_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `obat`
--
ALTER TABLE `obat`
  MODIFY `obat_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `pasien`
--
ALTER TABLE `pasien`
  MODIFY `pasien_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `pemeriksaan`
--
ALTER TABLE `pemeriksaan`
  MODIFY `pemeriksaan_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT untuk tabel `poli`
--
ALTER TABLE `poli`
  MODIFY `poli_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `resep_obat`
--
ALTER TABLE `resep_obat`
  MODIFY `resep_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `rujukan`
--
ALTER TABLE `rujukan`
  MODIFY `rujukan_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `alergi_pasien`
--
ALTER TABLE `alergi_pasien`
  ADD CONSTRAINT `alergi_pasien_ibfk_1` FOREIGN KEY (`pasien_id`) REFERENCES `pasien` (`pasien_id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `dokter`
--
ALTER TABLE `dokter`
  ADD CONSTRAINT `dokter_ibfk_1` FOREIGN KEY (`akun_id`) REFERENCES `akun` (`akun_id`) ON DELETE SET NULL,
  ADD CONSTRAINT `dokter_ibfk_2` FOREIGN KEY (`poli_id`) REFERENCES `poli` (`poli_id`) ON DELETE SET NULL;

--
-- Ketidakleluasaan untuk tabel `kunjungan`
--
ALTER TABLE `kunjungan`
  ADD CONSTRAINT `kunjungan_ibfk_1` FOREIGN KEY (`pasien_id`) REFERENCES `pasien` (`pasien_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `kunjungan_ibfk_2` FOREIGN KEY (`dokter_id`) REFERENCES `dokter` (`dokter_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `kunjungan_ibfk_3` FOREIGN KEY (`poli_id`) REFERENCES `poli` (`poli_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `kunjungan_ibfk_4` FOREIGN KEY (`didaftarkan_oleh`) REFERENCES `akun` (`akun_id`) ON DELETE SET NULL;

--
-- Ketidakleluasaan untuk tabel `pasien`
--
ALTER TABLE `pasien`
  ADD CONSTRAINT `pasien_ibfk_1` FOREIGN KEY (`akun_id`) REFERENCES `akun` (`akun_id`) ON DELETE SET NULL;

--
-- Ketidakleluasaan untuk tabel `pemeriksaan`
--
ALTER TABLE `pemeriksaan`
  ADD CONSTRAINT `pemeriksaan_ibfk_1` FOREIGN KEY (`kunjungan_id`) REFERENCES `kunjungan` (`kunjungan_id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `resep_obat`
--
ALTER TABLE `resep_obat`
  ADD CONSTRAINT `resep_obat_ibfk_1` FOREIGN KEY (`pemeriksaan_id`) REFERENCES `pemeriksaan` (`pemeriksaan_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `resep_obat_ibfk_2` FOREIGN KEY (`obat_id`) REFERENCES `obat` (`obat_id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `rujukan`
--
ALTER TABLE `rujukan`
  ADD CONSTRAINT `rujukan_ibfk_1` FOREIGN KEY (`pemeriksaan_id`) REFERENCES `pemeriksaan` (`pemeriksaan_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
