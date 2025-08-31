package com.example.arfathstore.ui.checkout;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.model.CartItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private EditText etShippingPostalCode;
    // Tambahkan ini bersama variabel lainnya
    private TextView tvServiceLabel;
    private RadioGroup radioGroupService;
    private List<Service> availableServices = new ArrayList<>();
    // User Info Views
    private TextView tvUserName;
    private EditText etShippingAddress, etShippingPhone;

    // Shipping Destination Views
    private Spinner spinnerProvince, spinnerCity, spinnerCourier;
    private Button btnCheckShipping;

    // Payment Method Views
    private RadioGroup radioPaymentMethod;
    private RadioButton radioCOD, radioTransfer;

    // Payment Summary Views
    private TextView tvSubtotal, tvShippingCost, tvShippingEstimation, tvTotalPayment;
    private Button btnPayNow;

    // Data
    private List<CartItem> cartItems;
    private double subtotal = 0;
    private double shippingCost = 0;
    private String shippingEstimation = "-";

    private List<Province> provinceList = new ArrayList<>();
    private List<City> cityList = new ArrayList<>();
    private Map<String, String> courierMap = new HashMap<>();

    private int selectedProvinceId = 0;
    private int selectedCityId = 0;
    private String selectedCourier = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.checkout_cart);

        // Initialize views
        initViews();

        // Panggil method baru untuk load profile
        loadUserProfile();
        // Load user data
        loadUserData();


        // Load cart items and calculate subtotal
        loadCartItems();

        // Setup province spinner
        setupProvinceSpinner();

        // Setup city spinner (will be enabled after province is selected)
        setupCitySpinner();

        // Setup courier spinner
        setupCourierSpinner();

        // Setup check shipping button


        // Setup payment method radio group
        setupPaymentMethod();

        // Setup pay now button
        setupPayNowButton();
    }

    private void initViews() {
        // User Info
        tvUserName = findViewById(R.id.tvUserName);
        etShippingAddress = findViewById(R.id.etShippingAddress);
        etShippingPhone = findViewById(R.id.etShippingPhone);
        tvServiceLabel = findViewById(R.id.tvServiceLabel);
        radioGroupService = findViewById(R.id.radioGroupService);
        etShippingPostalCode = findViewById(R.id.etShippingPostalCode);

        // Shipping Destination
        spinnerProvince = findViewById(R.id.spinnerProvince);
        spinnerCity = findViewById(R.id.spinnerCity);
        spinnerCourier = findViewById(R.id.spinnerCourier);


        // Payment Method
        radioPaymentMethod = findViewById(R.id.radioPaymentMethod);
        radioCOD = findViewById(R.id.radioCOD);
        radioTransfer = findViewById(R.id.radioTransfer);

        // Payment Summary
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvShippingCost = findViewById(R.id.tvShippingCost);
        tvShippingEstimation = findViewById(R.id.tvShippingEstimation);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        btnPayNow = findViewById(R.id.btnPayNow);
    }
    // Add this method to CheckoutActivity.java
    private void displayCartItems() {
        LinearLayout container = findViewById(R.id.containerCartItems);
        container.removeAllViews();

        if (cartItems == null || cartItems.isEmpty()) {
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        for (CartItem item : cartItems) {
            View itemView = inflater.inflate(R.layout.list_cart, container, false);

            // Set product data
            TextView tvProductName = itemView.findViewById(R.id.tvProductName);
            TextView tvPrice = itemView.findViewById(R.id.tvPrice);
            TextView tvQuantity = itemView.findViewById(R.id.tvQuantity);
            TextView tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            ImageView imgProduct = itemView.findViewById(R.id.imgProduct);
            ImageButton btnRemove = itemView.findViewById(R.id.btnRemove);

            // Hide delete button
            btnRemove.setVisibility(View.GONE);

            tvProductName.setText(item.getProduct().getMerk());

            tvPrice.setText(formatRupiah.format(item.getProduct().getHargaJual()));
            tvQuantity.setText(String.valueOf(item.getQuantity()));
            tvSubtotal.setText("Subtotal: " + formatRupiah.format(item.getSubtotal()));

            // Load product image using Glide
            String imageUrl = Config.BASE_URL + "Image_Product/" + item.getProduct().getFoto();
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.stat_notify_error) // Add an error image in your drawable folder
                    .into(imgProduct);

            // Add item to container
            container.addView(itemView);
        }
    }

    private void loadUserData() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "Guest");

        tvUserName.setText("Nama: " + name);

    }

    private void loadCartItems() {
        SharedPreferences sharedPreferences = getSharedPreferences("cart_prefs", MODE_PRIVATE);
        String json = sharedPreferences.getString("cart_items", null);

        if (json != null) {
            TypeToken<ArrayList<CartItem>> typeToken = new TypeToken<ArrayList<CartItem>>() {};
            cartItems = new Gson().fromJson(json, typeToken.getType());

            // Calculate subtotal
            for (CartItem item : cartItems) {
                subtotal += item.getSubtotal();
            }

            // Display cart items
            displayCartItems();
            updatePaymentSummary();
        }
    }

    private void loadUserProfile() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "");

        if (email.isEmpty()) return;

        String url = Config.BASE_URL + "get_profile.php?email=" + email;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getInt("result") == 1) {
                            JSONObject data = response.getJSONObject("data");

                            // Set nilai default dari profile
                            String address = data.getString("alamat");
                            String phone = data.getString("telp");
                            String postalCode = data.getString("kodepos");

                            etShippingAddress.setText(address);
                            etShippingPhone.setText(phone);
                            etShippingPostalCode.setText(postalCode);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    error.printStackTrace();
                }
        );

        queue.add(request);
    }
    private void setupProvinceSpinner() {
        String url = Config.BASE_URL + "get_provinsi.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONObject("rajaongkir").getJSONArray("results");
                        provinceList.clear();

                        // Add default empty option
                        provinceList.add(new Province("0", "Pilih Provinsi"));

                        for (int i = 0; i < results.length(); i++) {
                            JSONObject provinceObj = results.getJSONObject(i);
                            Province province = new Province(
                                    provinceObj.getString("province_id"),
                                    provinceObj.getString("province")
                            );
                            provinceList.add(province);
                        }

                        // Create adapter for spinner
                        ArrayAdapter<Province> adapter = new ArrayAdapter<>(
                                this, android.R.layout.simple_spinner_item, provinceList);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerProvince.setAdapter(adapter);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing province data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error loading provinces", Toast.LENGTH_SHORT).show();
                }
        );

        queue.add(request);

        // Set listener for province selection
        spinnerProvince.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) { // Skip the first "Pilih Provinsi" item
                    Province selectedProvince = provinceList.get(position);
                    selectedProvinceId = Integer.parseInt(selectedProvince.getId());
                    loadCities(selectedProvinceId);
                } else {
                    selectedProvinceId = 0;
                    spinnerCity.setEnabled(false);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupCitySpinner() {
        // Initialize with empty adapter
        ArrayAdapter<City> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, new ArrayList<>());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(adapter);
        spinnerCity.setEnabled(false);

        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && cityList.size() > 0) {
                    City selectedCity = cityList.get(position);
                    selectedCityId = Integer.parseInt(selectedCity.getId());
                    if (!selectedCourier.isEmpty()) {
                        calculateShippingCost();
                    }
                } else {
                    selectedCityId = 0;
                    radioGroupService.setVisibility(View.GONE);
                    tvServiceLabel.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadCities(int provinceId) {
        String url = Config.BASE_URL + "get_kota.php?province_id=" + provinceId;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONObject("rajaongkir").getJSONArray("results");
                        cityList.clear();

                        // Add default empty option
                        cityList.add(new City("0", "Pilih Kota/Kabupaten", "0"));

                        for (int i = 0; i < results.length(); i++) {
                            JSONObject cityObj = results.getJSONObject(i);
                            City city = new City(
                                    cityObj.getString("city_id"),
                                    cityObj.getString("city_name"),
                                    cityObj.getString("province_id")
                            );
                            cityList.add(city);
                        }

                        // Update city spinner
                        ArrayAdapter<City> adapter = new ArrayAdapter<>(
                                CheckoutActivity.this,
                                android.R.layout.simple_spinner_item,
                                cityList
                        );
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerCity.setAdapter(adapter);
                        spinnerCity.setEnabled(true);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(CheckoutActivity.this, "Error parsing city data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(CheckoutActivity.this, "Error loading cities", Toast.LENGTH_SHORT).show();
                }
        );

        queue.add(request);
    }

    private void setupCourierSpinner() {
        // Initialize courier options
        courierMap.put("jne", "JNE");
        courierMap.put("tiki", "TIKI");
        courierMap.put("pos", "POS Indonesia");

        List<String> courierNames = new ArrayList<>(courierMap.values());
        courierNames.add(0, "Pilih Kurir"); // Add default option

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, courierNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourier.setAdapter(adapter);

        spinnerCourier.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedCourier = getKeyFromValue(courierMap, courierNames.get(position));
                    if (selectedCityId > 0) {
                        calculateShippingCost();
                    }
                } else {
                    selectedCourier = "";
                    radioGroupService.setVisibility(View.GONE);
                    tvServiceLabel.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private String getKeyFromValue(Map<String, String> map, String value) {
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return null;
    }



    private void calculateShippingCost() {
        String url = Config.BASE_URL + "api_ongkir.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(
                Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        JSONObject rajaOngkir = jsonResponse.getJSONObject("rajaongkir");
                        JSONArray results = rajaOngkir.getJSONArray("results");

                        if (results.length() > 0) {
                            JSONObject courierResult = results.getJSONObject(0);
                            JSONArray costs = courierResult.getJSONArray("costs");

                            availableServices.clear();
                            radioGroupService.removeAllViews();

                            // Tampilkan pilihan service
                            for (int i = 0; i < costs.length(); i++) {
                                JSONObject service = costs.getJSONObject(i);
                                String serviceName = service.getString("service");
                                JSONArray costDetails = service.getJSONArray("cost");

                                if (costDetails.length() > 0) {
                                    JSONObject costDetail = costDetails.getJSONObject(0);
                                    double value = costDetail.getDouble("value");
                                    String etd = costDetail.getString("etd");

                                    availableServices.add(new Service(serviceName, value, etd));
                                }
                            }

                            // Tampilkan service options
                            showServiceOptions();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing response: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("destination", String.valueOf(selectedCityId));
                params.put("courier", selectedCourier);
                return params;
            }
        };

        queue.add(request);
    }

    // List untuk menyimpan RadioButton yang dibuat
    private final List<RadioButton> radioButtons = new ArrayList<>();
    private void showServiceOptions() {
        if (availableServices.isEmpty()) {
            radioGroupService.setVisibility(View.GONE);
            tvServiceLabel.setVisibility(View.GONE);
            return;
        }

        radioGroupService.setVisibility(View.VISIBLE);
        tvServiceLabel.setVisibility(View.VISIBLE);
        radioGroupService.removeAllViews();
        radioButtons.clear(); // Clear semua RadioButton lama

        LinearLayout mainContainer = new LinearLayout(this);
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        radioGroupService.addView(mainContainer);

        LinearLayout currentRow = null;
        int itemsInRow = 0;
        final int MAX_ITEMS_PER_ROW = 3;

        for (int i = 0; i < availableServices.size(); i++) {
            Service service = availableServices.get(i);

            if (itemsInRow % MAX_ITEMS_PER_ROW == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                mainContainer.addView(currentRow, rowParams);
            }

            RadioButton radioButton = new RadioButton(this);
            radioButton.setId(View.generateViewId());
            radioButton.setTag(service);
            radioButton.setText(service.name + "\n" + service.etd + " hari");
            radioButton.setPadding(8, 8, 8, 8);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            params.setMargins(4, 4, 4, 4);

            if (currentRow != null) {
                currentRow.addView(radioButton, params);
            }

            radioButtons.add(radioButton); // Simpan referensi

            radioButton.setOnClickListener(v -> {
                for (RadioButton rb : radioButtons) {
                    rb.setChecked(false);
                }
                radioButton.setChecked(true);

                Service selectedService = (Service) v.getTag();
                shippingCost = selectedService.cost;
                shippingEstimation = selectedService.etd + " hari";
                updatePaymentSummary();
            });

            if (i == 0) {
                radioButton.setChecked(true);
                shippingCost = service.cost;
                shippingEstimation = service.etd + " hari";
                updatePaymentSummary();
            }

            itemsInRow++;
        }
    }


    private void setupPaymentMethod() {
        // Default selection
        radioTransfer.setChecked(true);

        radioPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            // We'll handle payment method changes here if needed
        });
    }

    private void setupPayNowButton() {
        btnPayNow.setOnClickListener(v -> {
            // Validate all inputs
            if (etShippingAddress.getText().toString().trim().isEmpty()) {
                etShippingAddress.setError("Alamat pengiriman harus diisi");
                return;
            }
            if (etShippingPostalCode.getText().toString().trim().isEmpty()) {
                etShippingPostalCode.setError("Kode pos harus diisi");
                return;
            }

            if (etShippingPhone.getText().toString().trim().isEmpty()) {
                etShippingPhone.setError("Nomor telepon harus diisi");
                return;
            }

            if (selectedProvinceId == 0) {
                Toast.makeText(this, "Silakan pilih provinsi tujuan", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedCityId == 0) {
                Toast.makeText(this, "Silakan pilih kota/kabupaten tujuan", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedCourier.isEmpty()) {
                Toast.makeText(this, "Silakan pilih kurir", Toast.LENGTH_SHORT).show();
                return;
            }

            if (shippingCost == 0) {
                Toast.makeText(this, "Silakan cek ongkos kirim terlebih dahulu", Toast.LENGTH_SHORT).show();
                return;
            }

            // If all validations pass
            processPayment();
        });
    }

    private void processPayment() {
        SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "");
        String nama = sharedPreferences.getString("name", "");

        // Dapatkan data kota dan provinsi yang dipilih
        String kota = "";
        String provinsi = "";
        if (spinnerCity.getSelectedItemPosition() > 0) {
            City selectedCity = cityList.get(spinnerCity.getSelectedItemPosition());
            kota = selectedCity.getName();
        }
        if (spinnerProvince.getSelectedItemPosition() > 0) {
            Province selectedProvince = provinceList.get(spinnerProvince.getSelectedItemPosition());
            provinsi = selectedProvince.getName();
        }

        // Dapatkan metode pembayaran (0=COD, 1=Transfer)
        int metodebayar = radioCOD.isChecked() ? 0 : 1;

        try {
            // Siapkan data order
            JSONObject orderData = new JSONObject();
            orderData.put("email", email);
            orderData.put("subtotal", subtotal);
            orderData.put("ongkir", shippingCost);
            orderData.put("total_bayar", subtotal + shippingCost);
            orderData.put("alamat_kirim", etShippingAddress.getText().toString());
            orderData.put("telp_kirim", etShippingPhone.getText().toString());
            orderData.put("kota", kota);
            orderData.put("provinsi", provinsi);
            orderData.put("lamakirim", shippingEstimation);
            orderData.put("kodepos", etShippingPostalCode.getText().toString());
            orderData.put("metodebayar", metodebayar);
            orderData.put("buktibayar", ""); // Kosongkan dulu untuk COD
            orderData.put("status", 0); // Status 0 = menunggu pembayaran

            // Siapkan data order detail
            JSONArray orderDetails = new JSONArray();
            for (CartItem item : cartItems) {
                JSONObject detail = new JSONObject();
                detail.put("kode", item.getProduct().getKode());
                detail.put("harga", item.getProduct().getHargaJual());
                detail.put("qty", item.getQuantity());
                orderDetails.put(detail);
            }

            // Kirim data ke server
            sendOrderToServer(orderData.toString(), orderDetails.toString());

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error menyiapkan data order", Toast.LENGTH_SHORT).show();
        }
    }
    private void sendOrderToServer(String orderData, String orderDetails) {
        String url = Config.BASE_URL + "post_order.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(
                Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        int kode = jsonResponse.getInt("kode");
                        String pesan = jsonResponse.getString("pesan");

                        if (kode == 1) {
                            // Order berhasil, kosongkan keranjang
                            clearCart();

                            int orderId = jsonResponse.getInt("orderid");
                            Toast.makeText(this, "Order berhasil! No. Order: " + orderId, Toast.LENGTH_LONG).show();

                            // Kembali ke halaman utama atau tampilkan konfirmasi
                            finish();
                        } else {
                            Toast.makeText(this, "Gagal membuat order: " + pesan, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error mengirim order: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("order", orderData);
                params.put("order_detail", orderDetails);
                return params;
            }

            @Override
            public String getBodyContentType() {
                return "application/x-www-form-urlencoded; charset=UTF-8";
            }
        };

        queue.add(request);
    }
    private void clearCart() {
        SharedPreferences sharedPreferences = getSharedPreferences("cart_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("cart_items");
        editor.apply();
    }

    private void updatePaymentSummary() {
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        tvSubtotal.setText(formatRupiah.format(subtotal));
        tvShippingCost.setText(formatRupiah.format(shippingCost));
        tvShippingEstimation.setText(shippingEstimation);
        tvTotalPayment.setText(formatRupiah.format(subtotal + shippingCost));
    }

    // Model classes
    private static class Province {
        private String id;
        private String name;

        public Province(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() {
            return name;
        }
    }
    // Model class untuk Service
    private static class Service {
        String name;
        double cost;
        String etd;

        public Service(String name, double cost, String etd) {
            this.name = name;
            this.cost = cost;
            this.etd = etd;
        }
    }

    private static class City {
        private String id;
        private String name;
        private String provinceId;

        public City(String id, String name, String provinceId) {
            this.id = id;
            this.name = name;
            this.provinceId = provinceId;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getProvinceId() { return provinceId; }

        @Override
        public String toString() {
            return name;
        }
    }
}