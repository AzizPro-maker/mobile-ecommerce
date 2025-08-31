<?php
include "koneksimysql.php"; 
header('content-type: application/json'); 

// Buat koneksi
$conn = new mysqli($servername, $username, $password, $dbname);

// Periksa koneksi
if ($conn->connect_error) {
    die("Koneksi gagal: " . $conn->connect_error);
}

// Ambil kode produk dari parameter GET
$kode = $_GET['kode'] ?? '';

// Query untuk mengambil detail produk berdasarkan kode
$sql = "SELECT kode, merk, kategori, hargajual, stok, foto, deskripsi, view FROM tbl_product WHERE kode = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("s", $kode);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows > 0) {
    $product = $result->fetch_assoc();
    echo json_encode($product);
} else {
    echo json_encode(["error" => "Produk tidak ditemukan"]);
}

$stmt->close();
$conn->close();
?>