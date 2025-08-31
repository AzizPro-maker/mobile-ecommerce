<?php
include "koneksimysql.php"; 
header('content-type: application/json'); 


// Ambil kode produk dari parameter GET
$kode = $_GET['kode'] ?? '';

// Update view count di database
$sql = "UPDATE tbl_product SET view = view + 1 WHERE kode = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("s", $kode);
$stmt->execute();
$stmt->close();
$conn->close();

echo json_encode(["status" => "success"]);
?>