<?php
include "koneksimysql.php"; 
header('content-type: application/json'); 

$conn = new mysqli($servername, $username, $password, $dbname);
if ($conn->connect_error) die("Koneksi gagal: " . $conn->connect_error);

$kode = $_GET['kode'] ?? '';
$id_pelanggan = $_GET['id_pelanggan'] ?? '';

if ($kode && $id_pelanggan) {
    // Cek apakah sudah ada
    $stmt = $conn->prepare("SELECT 1 FROM tbl_produk_view WHERE produk_kode = ? AND pelanggan_id = ?");
    $stmt->bind_param("si", $kode, $id_pelanggan);
    $stmt->execute();
    $stmt->store_result();

    if ($stmt->num_rows == 0) {
        $stmt_insert = $conn->prepare("INSERT INTO tbl_produk_view (produk_kode, pelanggan_id) VALUES (?, ?)");
        $stmt_insert->bind_param("si", $kode, $id_pelanggan);
        $stmt_insert->execute();
    }

    // Ambil total viewer unik
    $stmt_count = $conn->prepare("SELECT COUNT(*) FROM tbl_produk_view WHERE produk_kode = ?");
    $stmt_count->bind_param("s", $kode);
    $stmt_count->execute();
    $stmt_count->bind_result($jumlah_view);
    $stmt_count->fetch();

    echo json_encode(["jumlah_view" => $jumlah_view]);
} else {
    echo json_encode(["error" => "Parameter tidak lengkap"]);
}

$conn->close();
?>
