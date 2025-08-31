package com.example.arfathstore.ui.checkout;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.model.Order;
import com.example.arfathstore.model.OrderDetail;
import com.example.arfathstore.network.VolleyMultipartRequest;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderHistoryActivity extends AppCompatActivity implements OrderHistoryAdapter.OnUploadProofListener {

    private static final String TAG = "OrderHistoryActivity";
    private static final int REQUEST_STORAGE_PERMISSION = 1001;
    private static final int PICK_IMAGE_REQUEST = 1002;
    private static final int REQUEST_MANAGE_STORAGE = 1003;

    private Uri imageUri;
    private int currentPaymentMethod;
    private RecyclerView recyclerView;
    private OrderHistoryAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private RequestQueue requestQueue;
    private int currentOrderIdForUpload = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_history);

        recyclerView = findViewById(R.id.rvOrderHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OrderHistoryAdapter(orderList, this);
        recyclerView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(this);
        loadOrderHistory();
    }

    @Override
    public void onUploadProofClick(int orderId, int paymentMethod) {
        currentOrderIdForUpload = orderId;
        currentPaymentMethod = paymentMethod;
        checkStoragePermission();
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+) menggunakan READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                requestPermission(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11 (API 30) ke atas
            openImageChooser();
        } else {
            // Android 10 dan bawah
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
    }

    private void requestPermission(String permission) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            new AlertDialog.Builder(this)
                    .setTitle("Izin Diperlukan")
                    .setMessage("Aplikasi membutuhkan izin untuk mengakses galeri agar dapat mengunggah bukti pembayaran")
                    .setPositiveButton("OK", (dialog, which) -> {
                        ActivityCompat.requestPermissions(
                                this,
                                new String[]{permission},
                                REQUEST_STORAGE_PERMISSION
                        );
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{permission},
                    REQUEST_STORAGE_PERMISSION
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permissions[0])) {
                    // Pengguna memilih "Jangan Tanya Lagi"
                    showPermissionSettingsDialog();
                } else {
                    Toast.makeText(this, "Izin dibutuhkan untuk memilih gambar", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void showPermissionSettingsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Izin Diperlukan")
                .setMessage("Anda telah menolak izin dan memilih 'Jangan Tanya Lagi'. Silakan aktifkan izin di Pengaturan Aplikasi")
                .setPositiveButton("Buka Pengaturan", (dialog, which) -> {
                    openAppSettings();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivityForResult(intent, REQUEST_MANAGE_STORAGE);
    }

    private void openImageChooser() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Log.e(TAG, "Error opening image chooser", e);
            Toast.makeText(this, "Tidak dapat membuka galeri", Toast.LENGTH_SHORT).show();
        }
    }
    private void displayProductImages(LinearLayout container, List<OrderDetail> details) {
        container.removeAllViews();

        // Convert dp to pixels
        int imageSize = (int) (80 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                imageSize,
                imageSize
        );
        params.setMargins(0, 0, 8, 0); // Add right margin between images

        for (OrderDetail detail : details) {
            ImageView imageView = new ImageView(this);
            imageView.setLayoutParams(params);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            // Load image using Glide
            String imageUrl = Config.BASE_URL + "Image_Product/" + detail.getKodeBrg() + ".jpg"; // Adjust based on your image naming
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.stat_notify_error)
                    .into(imageView);

            container.addView(imageView);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            uploadPaymentProof(imageUri);
        } else if (requestCode == REQUEST_MANAGE_STORAGE) {
            // Setelah kembali dari pengaturan, cek lagi permission
            checkStoragePermission();
        }
    }

    private void uploadPaymentProof(Uri imageUri) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mengunggah bukti pembayaran...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new Thread(() -> {
            try {
                // Get the actual file path from URI
                String filePath = getRealPathFromURI(imageUri);
                if (filePath == null) {
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Gagal mendapatkan path gambar", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                File file = new File(filePath);
                String fileName = "bukti_" + currentOrderIdForUpload + "_" + System.currentTimeMillis() + ".jpg";

                // Create connection
                URL url = new URL(Config.BASE_URL + "upload_bukti_bayar.php");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.setDoOutput(true);
                connection.setUseCaches(false);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Connection", "Keep-Alive");
                connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=*****");

                // Create output stream
                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());

                // Add text parameters
                writeFormField(outputStream, "trans_id", String.valueOf(currentOrderIdForUpload));
                writeFormField(outputStream, "metodebayar", String.valueOf(currentPaymentMethod));

                // Add file
                writeFile(outputStream, new FileInputStream(file), "buktibayar", fileName, "image/jpeg");

                // Finalize request
                outputStream.writeBytes("--*****--\r\n");
                outputStream.flush();
                outputStream.close();

                // Get response
                int responseCode = connection.getResponseCode();
                InputStream responseStream = responseCode == HttpURLConnection.HTTP_OK
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                String response = convertStreamToString(responseStream);
                responseStream.close();
                connection.disconnect();

                // Parse response
                JSONObject jsonResponse = new JSONObject(response);
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    try {
                        if (jsonResponse.getBoolean("status")) {
                            Toast.makeText(this, "Bukti bayar berhasil diunggah", Toast.LENGTH_SHORT).show();
                            loadOrderHistory(); // Refresh data
                        } else {
                            Toast.makeText(this, "Gagal: " + jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("UPLOAD", "Error uploading", e);
                });
            }
        }).start();
    }
    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor == null) return null;
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String path = cursor.getString(column_index);
        cursor.close();
        return path;
    }
    private void writeFormField(DataOutputStream outputStream, String name, String value) throws IOException {
        outputStream.writeBytes("--*****\r\n");
        outputStream.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
        outputStream.writeBytes(value + "\r\n");
    }

    private void writeFile(DataOutputStream outputStream, FileInputStream fileInputStream,
                           String fieldName, String fileName, String mimeType) throws IOException {
        outputStream.writeBytes("--*****\r\n");
        outputStream.writeBytes("Content-Disposition: form-data; name=\"" + fieldName +
                "\"; filename=\"" + fileName + "\"\r\n");
        outputStream.writeBytes("Content-Type: " + mimeType + "\r\n\r\n");

        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fileInputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.writeBytes("\r\n");
        fileInputStream.close();
    }
    private String convertStreamToString(InputStream is) {
        java.util.Scanner s = new java.util.Scanner(is).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }


    private void loadOrderHistory() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "");

        if (email.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                Config.BASE_URL + "get_orders.php?email=" + email,
                null,
                this::handleOrderResponse,
                error -> {
                    Log.e(TAG, "Error loading orders", error);
                    Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(jsonArrayRequest);
    }

    private void handleOrderResponse(org.json.JSONArray response) {
        try {
            orderList.clear();
            for (int i = 0; i < response.length(); i++) {
                JSONObject orderObj = response.getJSONObject(i);
                Order order = new Order();
                order.setTransId(orderObj.getInt("trans_id"));
                order.setTglOrder(orderObj.getString("tgl_order"));
                order.setAlamatKirim(orderObj.getString("alamat_kirim"));
                order.setKota(orderObj.getString("kota"));
                order.setProvinsi(orderObj.getString("provinsi"));
                order.setSubtotal(orderObj.getDouble("subtotal"));
                order.setOngkir(orderObj.getDouble("ongkir"));
                order.setTotalBayar(orderObj.getDouble("total_bayar"));
                order.setMetodeBayar(orderObj.getInt("metodebayar"));
                order.setLamakirim(orderObj.getString("lamakirim"));
                order.setStatus(orderObj.getInt("status"));

                if (orderObj.has("details") && !orderObj.isNull("details")) {
                    List<OrderDetail> details = new ArrayList<>();
                    for (int j = 0; j < orderObj.getJSONArray("details").length(); j++) {
                        JSONObject detailObj = orderObj.getJSONArray("details").getJSONObject(j);
                        OrderDetail detail = new OrderDetail();
                        detail.setKodeBrg(detailObj.getString("kode_brg"));
                        detail.setHargaJual(detailObj.getDouble("harga_jual"));
                        detail.setQty(detailObj.getInt("qty"));
                        detail.setBayar(detailObj.getDouble("bayar"));
                        details.add(detail);
                    }
                    order.setDetails(details);
                }
                orderList.add(order);
            }

            adapter.notifyDataSetChanged();

            if (orderList.isEmpty()) {
                Toast.makeText(this, "Belum ada riwayat pemesanan", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing order data", e);
            Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
        }
    }
}