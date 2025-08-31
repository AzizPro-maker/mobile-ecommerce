package com.example.arfathstore.ui.awal;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.model.Product;
import com.example.arfathstore.ui.product.ProductAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;

public class CategoryProductsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private String category;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_products, container, false);

        // ✅ Ambil kategori dari Bundle args
        if (getArguments() != null) {
            category = getArguments().getString("category");
        }

        // Set ActionBar title
        setupActionBar(category);

        // Setup RecyclerView
        recyclerView = root.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapter = new ProductAdapter(getContext(), productList);
        recyclerView.setAdapter(adapter);

        // Load products
        loadCategoryProducts();

        return root;
    }

    private void setupActionBar(String category) {
        if (getActivity() != null) {
            AppCompatActivity activity = (AppCompatActivity) getActivity();
            if (activity.getSupportActionBar() != null) {
                activity.getSupportActionBar().setTitle(category);
                activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }
    }

    private void loadCategoryProducts() {
        String url = Config.PRODUCTS_URL;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        List<Product> allProducts = new Gson().fromJson(response.toString(),
                                new TypeToken<List<Product>>(){}.getType());

                        productList.clear();
                        for (Product product : allProducts) {
                            // Debug: Log kategori produk dan kategori yang dicari
                            Log.d("PRODUCT_CATEGORY", "DB Kategori: " + product.getKategori() +
                                    ", Dicari: " + category);

                            // Perbaikan filter (case insensitive dan trim whitespace)
                            if (product.getKategori() != null &&
                                    product.getKategori().equalsIgnoreCase(category)) {
                                productList.add(product);
                            }
                        }

                        // Debug: Jumlah produk yang ditemukan
                        Log.d("PRODUCT_COUNT", "Jumlah produk: " + productList.size());

                        if (productList.isEmpty()) {
                            Toast.makeText(getContext(),
                                    "Tidak ada produk dalam kategori: " + category,
                                    Toast.LENGTH_SHORT).show();
                        }

                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        Log.e("LOAD_ERROR", "Error: " + e.getMessage());
                        Toast.makeText(getContext(), "Gagal memuat produk", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("NETWORK_ERROR", "Error: " + error.getMessage());
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(request);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Reset ActionBar when leaving this fragment
        if (getActivity() != null) {
            AppCompatActivity activity = (AppCompatActivity) getActivity();
            if (activity.getSupportActionBar() != null) {
                activity.getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                setupActionBar("Welcome to Arfath Store"); // Reset to default title
            }
        }
    }
}