<?php
include 'koneksimysql.php';

header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

// Pastikan permintaan adalah POST
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Debug received data
    error_log(print_r($_POST, true));
    error_log(print_r($_FILES, true));

    // Cek apakah ada file dan trans_id
    if (isset($_POST['trans_id']) && isset($_FILES['buktibayar'])) {
        $trans_id = $_POST['trans_id'];
        $metodebayar = isset($_POST['metodebayar']) ? (int)$_POST['metodebayar'] : 1;
        $file = $_FILES['buktibayar'];

        // Validasi file gambar
        $allowed_ext = ['jpg', 'jpeg', 'png', 'gif'];
        $file_name = $file['name'];
        $file_tmp = $file['tmp_name'];
        $file_size = $file['size'];

        $ext = strtolower(pathinfo($file_name, PATHINFO_EXTENSION));

        if (!in_array($ext, $allowed_ext)) {
            echo json_encode([
                'status' => false,
                'message' => 'Format file tidak didukung (hanya jpg, jpeg, png, gif)'
            ]);
            exit;
        }

        if ($file_size > 2000000) {
            echo json_encode([
                'status' => false,
                'message' => 'Ukuran file maksimal 2MB'
            ]);
            exit;
        }

        // Generate nama file unik
        $newFileName = 'bukti_' . $trans_id . '_' . time() . '.' . $ext;
        $upload_path = 'images/bukti_pembayaran/' . $newFileName;

        // Buat folder jika belum ada
        if (!file_exists('images/bukti_pembayaran')) {
            mkdir('images/bukti_pembayaran', 0777, true);
        }

        // Pindahkan file ke folder images/bukti_pembayaran/
        if (move_uploaded_file($file_tmp, $upload_path)) {
            // Update status berdasarkan metode pembayaran
            $newStatus = ($metodebayar == 0) ? 3 : 1; // 0=COD->3=Selesai, 1=Transfer->1=Diproses
            
            // Simpan nama file ke database
            $query = "UPDATE tbl_order SET buktibayar = '$newFileName', status = '$newStatus' WHERE trans_id = '$trans_id'";
            $result = mysqli_query($conn, $query);

            if ($result) {
                echo json_encode([
                    'status' => true,
                    'message' => 'Upload bukti bayar berhasil',
                    'filename' => $newFileName
                ]);
            } else {
                echo json_encode([
                    'status' => false,
                    'message' => 'Gagal update database',
                    'error' => mysqli_error($conn)
                ]);
            }
        } else {
            echo json_encode([
                'status' => false,
                'message' => 'Gagal upload file'
            ]);
        }
    } else {
        echo json_encode([
            'status' => false,
            'message' => 'Parameter tidak lengkap',
            'received_post' => $_POST,
            'received_files' => $_FILES
        ]);
    }
} else {
    echo json_encode([
        'status' => false,
        'message' => 'Method harus POST'
    ]);
}