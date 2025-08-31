package com.example.arfathstore.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arfathstore.R;

public class ContactUsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        TextView tvAddress = findViewById(R.id.tvAddress);
        TextView tvPhone = findViewById(R.id.tvPhone);
        WebView webViewMap = findViewById(R.id.webViewMap);
        Button btnOpenMaps = findViewById(R.id.btnOpenMaps);

        // Set alamat dan telepon
        tvAddress.setText("Jl. Gajah Raya No.17a, Sambirejo, Kec. Gayamsari, Kota Semarang, Jawa Tengah");
        tvPhone.setText("0813-2516-8320");

        // Setup WebView untuk peta
        setupMapWebView(webViewMap);

        // Handle button click to open native maps app
        btnOpenMaps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Coordinates for the location
                String latitude = "-6.9815";
                String longitude = "110.4476";

                // Create a URI for the location
                Uri gmmIntentUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" +
                        Uri.encode("Jl. Gajah Raya No.17a, Sambirejo, Kec. Gayamsari, Kota Semarang, Jawa Tengah"));

                // Create an Intent to open the maps app
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");

                // Verify that there's an app that can handle the intent
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    // If Google Maps app is not installed, open in browser
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/maps?q=" + latitude + "," + longitude));
                    startActivity(browserIntent);
                }
            }
        });
    }

    private void setupMapWebView(WebView webView) {
        // Aktifkan JavaScript (diperlukan untuk Google Maps)
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        // Atur WebViewClient untuk menangani navigasi di dalam WebView
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Biarkan WebView menangani semua URL
                return false;
            }
        });

        // Load URL Google Maps
        String mapsUrl = "https://www.google.com/maps/place/" +
                "-6.982773,110.448755" + // Koordinat latitude,longitude
                "/@-6.9815,110.4476,17z"; // Zoom level 17

        webView.loadUrl(mapsUrl);
    }
}