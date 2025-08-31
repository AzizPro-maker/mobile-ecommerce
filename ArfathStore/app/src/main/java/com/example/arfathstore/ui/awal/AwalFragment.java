package com.example.arfathstore.ui.awal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.databinding.FragmentAwalBinding;
import com.example.arfathstore.model.CartItem;
import com.example.arfathstore.model.Product;
import com.example.arfathstore.ui.cart.CartFragment;
import com.example.arfathstore.ui.product.ProductDetailActivity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AwalFragment extends Fragment {

    private FragmentAwalBinding binding;
    private List<Product> allProducts = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAwalBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        setupActionBar();
        setupImageSlider();
        setupCategoryClicks();
        loadProducts();

        return root;
    }

    private void setupActionBar() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", 0);
        boolean isGuest = sharedPreferences.getBoolean("is_guest", false);
        String name = sharedPreferences.getString("name", "");

        if (getActivity() != null) {
            AppCompatActivity activity = (AppCompatActivity) getActivity();
            if (activity.getSupportActionBar() != null) {
                String title = isGuest || name.isEmpty() ?
                        "Welcome to Arfath Store" : "Welcome, " + name;
                activity.getSupportActionBar().setTitle(title);
            }
        }
    }

    private void setupImageSlider() {
        ImageSlider imageSlider = binding.imageSlider;
        ArrayList<SlideModel> slideModels = new ArrayList<>();

        slideModels.add(new SlideModel(R.drawable.bn_basket, ScaleTypes.FIT));
        slideModels.add(new SlideModel(R.drawable.bn_bola, ScaleTypes.FIT));
        slideModels.add(new SlideModel(R.drawable.bn_basket2, ScaleTypes.FIT));
        slideModels.add(new SlideModel(R.drawable.bn_mk, ScaleTypes.FIT));

        imageSlider.setImageList(slideModels, ScaleTypes.FIT);
    }
    private void setupCategoryClicks() {
        binding.bolaSepak.setOnClickListener(v -> openCategoryProducts("Bola Sepak"));
        binding.bolaBasket.setOnClickListener(v -> openCategoryProducts("Bola Basket"));
        binding.bolaFutsal.setOnClickListener(v -> openCategoryProducts("Bola Futsal"));
        binding.bolaVolley.setOnClickListener(v -> openCategoryProducts("Bola Volley"));
    }

    private void openCategoryProducts(String category) {
        Bundle args = new Bundle();
        args.putString("category", category);

        CategoryProductsFragment fragment = new CategoryProductsFragment();
        fragment.setArguments(args);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment) // Sesuaikan dengan ID container Anda
                .addToBackStack(null)
                .commit();
    }

    private void loadProducts() {
        // Load popular products (most checked out)
        JsonArrayRequest popularRequest = new JsonArrayRequest(Request.Method.GET,
                Config.BASE_URL + "get_popular_products.php", null,
                response -> {
                    try {
                        List<Product> popularProducts = new Gson().fromJson(response.toString(),
                                new TypeToken<List<Product>>(){}.getType());

                        // Tampilkan produk populer di layoutPopularProducts
                        showProducts(binding.layoutPopularProducts, popularProducts);

                        // Kemudian load semua produk untuk recommended section
                        loadAllProducts();

                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error loading popular products", Toast.LENGTH_SHORT).show();
                        Log.e("PopularProducts", "Error: " + e.getMessage());
                    }
                },
                error -> {
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    // Jika error, tetap load semua produk
                    loadAllProducts();
                });

        Volley.newRequestQueue(requireContext()).add(popularRequest);
    }

    private void loadAllProducts() {
        // Load semua produk untuk recommended section
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, Config.PRODUCTS_URL, null,
                response -> {
                    try {
                        allProducts = new Gson().fromJson(response.toString(),
                                new TypeToken<List<Product>>(){}.getType());

                        // Urutkan produk berdasarkan view count (terbanyak ke terkecil)
                        Collections.sort(allProducts, (p1, p2) ->
                                Integer.compare(p2.getView(), p1.getView()));

                        // Ambil 4 produk dengan view count terbanyak
                        List<Product> recommendedProducts = allProducts.subList(0,
                                Math.min(4, allProducts.size()));

                        showProducts(binding.layoutRecommendedProducts, recommendedProducts);

                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error loading all products", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void showProducts(LinearLayout container, List<Product> products) {
        container.removeAllViews();

        for (Product product : products) {
            View productView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_product_horizontal, container, false);

            // Set data produk
            TextView tvName = productView.findViewById(R.id.tvName);
            TextView tvPrice = productView.findViewById(R.id.tvPrice);
            TextView tvStock = productView.findViewById(R.id.tvStock);
            ImageView ivProduct = productView.findViewById(R.id.ivProduct);
            ImageButton btnCart = productView.findViewById(R.id.btnKeranjang);

            tvName.setText(product.getMerk());
            tvPrice.setText(formatPrice(product.getHargaJual()));
            tvStock.setText("Stok: " + product.getStok());

            // Load image menggunakan Glide
            String imageUrl = Config.BASE_URL + "Image_Product/" + product.getFoto();
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.stat_notify_error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(ivProduct);

            // Click listener untuk detail produk
            productView.setOnClickListener(v -> {
                // Kirim request untuk update view count
                String updateUrl = Config.BASE_URL + "update_view.php?kode=" + product.getKode();
                JsonArrayRequest updateRequest = new JsonArrayRequest(Request.Method.GET, updateUrl, null,
                        response -> {
                            // Setelah view count diupdate, buka detail produk
                            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
                            intent.putExtra("product_code", product.getKode());
                            startActivity(intent);
                        },
                        error -> {
                            // Jika ada error, tetap buka detail produk
                            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
                            intent.putExtra("product_code", product.getKode());
                            startActivity(intent);
                        });
                Volley.newRequestQueue(getContext()).add(updateRequest);
            });

            // Click listener untuk tambah ke keranjang
            btnCart.setOnClickListener(v -> {
                SharedPreferences sharedPrefs = requireActivity().getSharedPreferences("cart_prefs", Context.MODE_PRIVATE);
                String cartJson = sharedPrefs.getString("cart_items", "[]");

                // Parse existing cart items
                Type type = new TypeToken<ArrayList<CartItem>>(){}.getType();
                ArrayList<CartItem> cartItems = new Gson().fromJson(cartJson, type);

                // Check if product already in cart
                boolean exists = false;
                for (CartItem item : cartItems) {
                    if (item.getProduct().getKode().equals(product.getKode())) {
                        item.setQuantity(item.getQuantity() + 1);
                        exists = true;
                        break;
                    }
                }

                // If not exists, add new item
                if (!exists) {
                    cartItems.add(new CartItem(product, 1));
                }

                // Save back to SharedPreferences
                sharedPrefs.edit()
                        .putString("cart_items", new Gson().toJson(cartItems))
                        .apply();

                Toast.makeText(getContext(), product.getMerk() + " ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
            });

            container.addView(productView);
        }
    }

    private String formatPrice(double price) {
        return String.format(Locale.getDefault(), "Rp%,.0f", price);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}