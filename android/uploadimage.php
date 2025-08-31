<?php 
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

require_once 'koneksimysql.php';

// Determine upload directory based on request type
$uploadType = isset($_POST['upload_type']) ? $_POST['upload_type'] : 'profile';
$BASE_URL_IMAGE = ($uploadType == 'payment') ? "./android/bukti_pembayaran/" : "./images/";

// Generate filename
$filename = ($uploadType == 'payment') ? 
    "payment_".$_POST['trans_id']."_".date("YmdHis").rand(9,999).".jpg" : 
    "img".date("YmdHis").rand(9,999).".jpg";

$res = array(); 
$kode = ""; 
$pesan = ""; 

if($_SERVER['REQUEST_METHOD'] == "POST") { 
    // Pastikan folder ada dan writable
    if (!file_exists($BASE_URL_IMAGE)) {
        mkdir($BASE_URL_IMAGE, 0777, true);
    }

    // Validasi file
    $allowedTypes = ['image/jpeg', 'image/png', 'image/gif'];
    if (!in_array($_FILES['imageupload']['type'], $allowedTypes)) {
        $kode = 0;
        $pesan = "Hanya file gambar (JPEG, PNG, GIF) yang diizinkan";
        echo json_encode(compact('kode', 'pesan'));
        exit;
    }

    if(isset($_FILES['imageupload'])) { 
        $dest = $BASE_URL_IMAGE.$filename;
        
        if(move_uploaded_file($_FILES['imageupload']['tmp_name'], $dest)) {
            // Jika upload payment proof, update tbl_order
            if ($uploadType == 'payment') {
                $orderId = $_POST['trans_id'];
                $paymentMethod = $_POST['metodebayar'];
                $newStatus = ($paymentMethod == 0) ? 3 : 1; // 0=COD->3=Selesai, 1=Transfer->1=Diproses
                
                $stmt = $conn->prepare("UPDATE tbl_order SET buktibayar = ?, status = ? WHERE trans_id = ?");
                $stmt->bind_param("sii", $filename, $newStatus, $orderId);
                
                if($stmt->execute()) {
                    $kode = 1;
                    $pesan = "Bukti pembayaran berhasil diupload";
                } else {
                    $kode = 0;
                    $pesan = "Gagal update database";
                }
                $stmt->close();
            } else {
                // Untuk upload profile (existing functionality)
                $stmt = $conn->prepare("INSERT INTO images (filename, path) VALUES (?, ?)");
                $stmt->bind_param("ss", $filename, $dest);
                
                if($stmt->execute()) {
                    $kode = 1;
                    $pesan = "Upload Sukses";
                } else {
                    $kode = 0;
                    $pesan = "Database Error";
                }
                $stmt->close();
            }
        } else {
            $kode = 0;
            $pesan = "Upload Gagal";
        }
    } else {
        $kode = 0;
        $pesan = "Tidak ada file yang diupload";
    }
} else {
    $kode = 0;
    $pesan = "Request Invalid";
}

$res['kode'] = $kode;
$res['pesan'] = $pesan;
$res['filename'] = $filename;
echo json_encode($res);
?>