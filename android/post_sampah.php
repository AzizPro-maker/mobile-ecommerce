<?php
include "koneksimysql.php";
header('Content-Type: application/json');

// Cek apakah metode HTTP adalah POST
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Ambil data dari permintaan POST
    $nama_penjual = $_POST['nama_penjual'] ?? '';
    $no_telp = $_POST['no_telp'] ?? '';
    $kategori_sampah = $_POST['kategori_sampah'] ?? '';
    $harga = $_POST['harga'] ?? 0;
    $berat = $_POST['berat'] ?? 0;
    $total_bayar = $_POST['total_bayar'] ?? 0;

    // Validasi input
    if (empty($nama_penjual) || empty($no_telp) || empty($kategori_sampah) || $harga <= 0 || $berat <= 0) {
        $response = [
            "status" => "error",
            "message" => "Mohon lengkapi semua data dengan benar."
        ];
        echo json_encode($response);
        exit;
    }

    // Query untuk menyimpan data ke tabel tb_transaksi
    $query = "INSERT INTO tb_transaksi (nama_penjual, no_telp, kategori_sampah, harga, berat, total_bayar) 
              VALUES ('$nama_penjual', '$no_telp', '$kategori_sampah', $harga, $berat, $total_bayar)";

    // Eksekusi query
    if (mysqli_query($conn, $query)) {
        $response = [
            "status" => "success",
            "message" => "Data berhasil disimpan."
        ];
    } else {
        $response = [
            "status" => "error",
            "message" => "Gagal menyimpan data: " . mysqli_error($conn)
        ];
    }

    // Tampilkan response dalam format JSON
    echo json_encode($response);
} else {
    // Jika metode bukan POST
    $response = [
        "status" => "error",
        "message" => "Metode tidak valid. Gunakan POST."
    ];
    echo json_encode($response);
}

// Tutup koneksi database
mysqli_close($conn);
?>