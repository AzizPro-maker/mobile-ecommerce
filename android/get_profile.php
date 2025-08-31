<?php 
include "koneksimysql.php"; 
header('content-type: application/json'); 

$email = $_GET['email']; 
$datauser = array(); 
$getstatus = 0; 

// Modifikasi query untuk mengambil profile_image
$sql = "SELECT *, 
        (SELECT filename FROM images WHERE filename = tbl_pelanggan.profile_image LIMIT 1) as profile_image 
        FROM tbl_pelanggan 
        WHERE email = '" . mysqli_real_escape_string($conn, $email) . "'";

$hasil = mysqli_query($conn, $sql); 
$data = mysqli_fetch_object($hasil);

if(!$data) { 
    $getstatus = 0; 
} else { 
    $getstatus = 1; 
    $datauser = array(
        'email' => $data->email, 
        'nama' => $data->nama, 
        'alamat' => $data->alamat, 
        'kota' => $data->kota, 
        'provinsi' => $data->provinsi, 
        'kodepos' => $data->kodepos, 
        'telp' => $data->telp,
        'profile_image' => $data->profile_image // Tambahkan ini
    ); 
} 

echo json_encode(array('result' => $getstatus, 'data' => $datauser));
?>