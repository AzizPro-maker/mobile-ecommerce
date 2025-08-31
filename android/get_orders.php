<?php
include 'koneksimysql.php';

$email = $_GET['email'] ?? '';

// Tambahkan GROUP BY untuk menghindari duplikat
$query = "SELECT * FROM tbl_order 
          WHERE email = ? 
          GROUP BY trans_id
          ORDER BY trans_id DESC";

$stmt = $conn->prepare($query);
$stmt->bind_param("s", $email);
$stmt->execute();
$result = $stmt->get_result();

$orders = array();
while ($row = $result->fetch_assoc()) {
    $orders[] = $row;
}

echo json_encode($orders);
?>