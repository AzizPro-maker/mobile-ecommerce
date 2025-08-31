package com.example.arfathstore.ui.product;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.model.Product;
import com.squareup.picasso.Picasso;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.NumberFormat;

public class ProductDetailActivity extends AppCompatActivity {
    private Product product;
    private ImageView imageProduct;
    private TextView tvMerk, tvHarga, tvStok, tvDeskripsi, tvKategori, tvViewCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        imageProduct = findViewById(R.id.imageProduct);
        tvMerk = findViewById(R.id.tvMerk);
        tvKategori = findViewById(R.id.tvKategori);
        tvHarga = findViewById(R.id.tvHarga);
        tvStok = findViewById(R.id.tvStok);
        tvDeskripsi = findViewById(R.id.tvDeskripsi);
        tvViewCount = findViewById(R.id.tvViewCount);

        String productCode = getIntent().getStringExtra("product_code");
        loadProductDetail(productCode);
    }

    private void loadProductDetail(String productCode) {
        String url = Config.PRODUCT_DETAIL_URL + "?kode=" + productCode ;

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject productObj = new JSONObject(response);

                        tvMerk.setText(productObj.getString("merk"));
                        tvKategori.setText(productObj.getString("kategori"));
                        tvHarga.setText("Rp " + NumberFormat.getInstance().format(productObj.getDouble("hargajual")));
                        tvDeskripsi.setText(productObj.getString("deskripsi"));

                        // Set view count from database
                        tvViewCount.setText(String.valueOf(productObj.getInt("view")));


                        Picasso.get()
                                .load(Config.IMAGE_URL + productObj.getString("foto"))
                                .into(imageProduct);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(stringRequest);
    }
}