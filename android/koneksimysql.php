<?php

define('host', 'localhost');
define('user', 'azizamar_azizamar');
define('password', 'aziz@123A');
define('database', 'azizamar_android');

$conn = mysqli_connect(host, user, password, database);
if (!$conn) {
    echo "Koneksi Gagal : " . mysqli_connect_error();
    exit();
}