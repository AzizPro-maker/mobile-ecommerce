<?php
header('Content-Type: application/json');
$province_id = isset($_GET['province_id']) ? $_GET['province_id'] : '';
$curl = curl_init();
curl_setopt_array($curl, array(
  CURLOPT_URL => "https://api.rajaongkir.com/starter/city?province=".$province_id,
  CURLOPT_RETURNTRANSFER => true,
  CURLOPT_ENCODING => "",
  CURLOPT_MAXREDIRS => 10,
  CURLOPT_TIMEOUT => 30,
  CURLOPT_HTTP_VERSION => CURL_HTTP_VERSION_1_1,
  CURLOPT_CUSTOMREQUEST => "GET",
  CURLOPT_HTTPHEADER => array(
    "key: 60d6748c833b39138a38cc90c541d3c6"
  ),
));

$response = curl_exec($curl);
$err = curl_error($curl);
curl_close($curl);

echo $err ? json_encode(['error' => $err]) : $response;
?>