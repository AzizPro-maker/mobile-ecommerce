package com.example.arfathstore.ui.cart;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.arfathstore.R;
import com.example.arfathstore.auth.LoginActivity;
import com.example.arfathstore.model.CartItem;
import com.example.arfathstore.model.Product;
import com.example.arfathstore.ui.checkout.CheckoutActivity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment implements CartAdapter.OnCartItemListener {

    private RecyclerView recyclerView;
    private TextView tvTotal;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private SharedPreferences sharedPreferences;
    private static final String CART_PREFS = "cart_prefs";


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewOrders);
        tvTotal = view.findViewById(R.id.tvTotal);
        sharedPreferences = requireActivity().getSharedPreferences(CART_PREFS, Context.MODE_PRIVATE);

        loadCartItems();
        setupRecyclerView();

        // Add checkout button
        Button btnCheckout = view.findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Keranjang belanja kosong", Toast.LENGTH_SHORT).show();
            } else {
                // Cek status login user
                SharedPreferences userPrefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                boolean isGuest = userPrefs.getBoolean("is_guest", false);
                boolean isLoggedIn = userPrefs.getBoolean("is_logged_in", false);

                if (isLoggedIn && !isGuest) {
                    // User sudah login, lanjut ke checkout
                    Intent intent = new Intent(getActivity(), CheckoutActivity.class);
                    startActivity(intent);
                } else {
                    // Guest, arahkan ke login
                    Toast.makeText(getContext(), "Silahkan login terlebih dahulu untuk checkout", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    startActivity(intent);
                }
            }
        });
        return view;
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(requireContext(), cartItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
        updateTotal();
    }

    private void loadCartItems() {
        String json = sharedPreferences.getString("cart_items", null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<CartItem>>() {}.getType();
            cartItems = new Gson().fromJson(json, type);
        }
    }

    private void saveCartItems() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = new Gson().toJson(cartItems);
        editor.putString("cart_items", json);
        editor.apply();
    }

    public void addToCart(Product product) {
        // Cek apakah produk sudah ada di keranjang
        for (CartItem item : cartItems) {
            if (item.getProduct().getKode().equals(product.getKode())) {
                item.setQuantity(item.getQuantity() + 1);
                adapter.notifyDataSetChanged();
                saveCartItems();
                updateTotal();
                return;
            }
        }

        // Jika belum ada, tambahkan baru
        cartItems.add(new CartItem(product, 1));
        adapter.notifyDataSetChanged();
        saveCartItems();
        updateTotal();
    }

    @Override
    public void onRemoveItem(int position) {
        cartItems.remove(position);
        adapter.notifyItemRemoved(position);
        saveCartItems();
        updateTotal();
    }

    @Override
    public void onQuantityChanged(int position, int newQuantity) {
        CartItem item = cartItems.get(position);
        item.setQuantity(newQuantity);
        adapter.notifyItemChanged(position);
        saveCartItems();
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        tvTotal.setText("Total Bayar: " + formatRupiah.format(total));
    }
}