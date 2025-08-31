<?php
header('Content-Type: application/json');
require_once 'koneksimysql.php';

$response = ['result' => 0, 'message' => ''];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $email = $_POST['email'] ?? '';
    $profileImage = $_POST['profile_image'] ?? '';
    
    $stmt = $conn->prepare("UPDATE tbl_pelanggan SET profile_image = ? WHERE email = ?");
    $stmt->bind_param("ss", $profileImage, $email);
    
    if ($stmt->execute()) {
        $response['result'] = 1;
        $response['message'] = 'Profile image updated';
    } else {
        $response['message'] = 'Database error';
    }
    
    $stmt->close();
} else {
    $response['message'] = 'Invalid request';
}

echo json_encode($response);
?>