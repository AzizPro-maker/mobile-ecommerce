package com.example.arfathstore;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import com.example.arfathstore.auth.LoginActivity;
import com.example.arfathstore.ui.awal.AwalFragment;
import com.example.arfathstore.ui.cart.CartFragment;
import com.example.arfathstore.ui.product.ProductsFragment;
import com.example.arfathstore.ui.profile.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private Fragment fragment;
    private CartFragment cartFragment;
    private AwalFragment awalFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi fragment
        cartFragment = new CartFragment();
        awalFragment = new AwalFragment();

        // Set username in toolbar
        SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isGuest = sharedPreferences.getBoolean("is_guest", false);
        String name = sharedPreferences.getString("name", "");

        if (isGuest) {
            getSupportActionBar().setTitle("Welcome");
        } else {
            getSupportActionBar().setTitle("Welcome, " + name);
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(navListener);

        // Load default fragment (AwalFragment)
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, awalFragment)
                .commit();
    }

    public CartFragment getCartFragment() {
        return cartFragment;
    }

    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            item -> {
                int itemId = item.getItemId();
                SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
                boolean isGuest = sharedPreferences.getBoolean("is_guest", false);

                if (itemId == R.id.nav_awal) {
                    fragment = awalFragment;
                } else if (itemId == R.id.nav_products) {
                    fragment = new ProductsFragment();
                } else if (itemId == R.id.nav_cart) {
                    fragment = cartFragment;
                } else if (itemId == R.id.nav_profile) {
                    if (isGuest) {
                        // Redirect to login if guest tries to access profile
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        Toast.makeText(this, "Silahkan Login Telebih Dahulu", Toast.LENGTH_SHORT).show();
                        return false;
                    } else {
                        fragment = new ProfileFragment();
                    }
                } else {
                    return false;
                }

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
                return true;
            };
}