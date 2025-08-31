package com.example.arfathstore.ui.product;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.arfathstore.Config;
import com.example.arfathstore.MainActivity;
import com.example.arfathstore.R;
import com.example.arfathstore.model.Product;
import com.example.arfathstore.ui.cart.CartFragment;
import com.squareup.picasso.Picasso;
import java.text.NumberFormat;
import java.util.List;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

// ProductAdapter.java
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private Context context;
    private List<Product> productList;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @Override
    public ProductViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_produk, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ProductViewHolder holder, int position) {
        // 1. Null check untuk produk
        if (productList == null || position < 0 || position >= productList.size()) {
            return;
        }

        Product product = productList.get(position);
        if (product == null) {
            return;
        }

        // 2. Set data produk
        holder.tvMerk.setText(product.getMerk() != null ? product.getMerk() : "");
        holder.tvHarga.setText("Rp " + NumberFormat.getInstance().format(product.getHargaJual()));

        // 3. Handle stok
        boolean isAvailable = product.getStok() > 0;
        holder.tvStok.setText(isAvailable ? "Tersedia" : "Tidak Tersedia");
        holder.tvStok.setTextColor(ContextCompat.getColor(context,
                isAvailable ? android.R.color.holo_green_dark : android.R.color.holo_red_dark));
        holder.btnKeranjang.setEnabled(isAvailable);

        // 4. Load image dengan error handling
        try {
            Glide.with(context)
                    .load(Config.IMAGE_URL + product.getFoto())
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.stat_notify_error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(holder.imageProduct);
        } catch (Exception e) {
            Log.e("GlideError", "Error loading image", e);
        }

        // 5. Click listener untuk keranjang (optimasi dengan setTag)
        holder.btnKeranjang.setTag(position);
        holder.btnKeranjang.setOnClickListener(v -> {
            int clickedPosition = (int) v.getTag();
            Product clickedProduct = productList.get(clickedPosition);

            if (clickedProduct.getStok() > 0) {
                if (context instanceof MainActivity) {
                    MainActivity activity = (MainActivity) context;
                    CartFragment cartFragment = activity.getCartFragment();

                    if (cartFragment != null) {
                        cartFragment.addToCart(clickedProduct);
                        Toast.makeText(context,
                                clickedProduct.getMerk() + " ditambahkan ke keranjang",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(context, "Stok tidak tersedia", Toast.LENGTH_SHORT).show();
            }
        });

        // 6. Click listener untuk item produk
        holder.itemView.setTag(position);
        holder.itemView.setOnClickListener(v -> {
            int clickedPosition = (int) v.getTag();
            Product clickedProduct = productList.get(clickedPosition);

            String updateUrl = Config.BASE_URL + "update_view.php?kode=" + clickedProduct.getKode();
            StringRequest updateRequest = new StringRequest(Request.Method.GET, updateUrl,
                    response -> openProductDetail(clickedProduct.getKode()),
                    error -> openProductDetail(clickedProduct.getKode()));

            Volley.newRequestQueue(context).add(updateRequest);
        });

        // 7. Pastikan ImageView tidak menangkap click
        holder.imageProduct.setClickable(false);
        holder.imageProduct.setOnClickListener(null); // Tidak perlu karena sudah di-handle oleh itemView
    }

    // Helper method untuk membuka detail produk
    private void openProductDetail(String productCode) {
        Intent intent = new Intent(context, ProductDetailActivity.class);
        intent.putExtra("product_code", productCode);
        context.startActivity(intent);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProduct;
        TextView tvMerk, tvHarga, tvStok;
        ImageButton btnKeranjang;

        public ProductViewHolder(View itemView) {
            super(itemView);
            imageProduct = itemView.findViewById(R.id.imageProduct);
            tvMerk = itemView.findViewById(R.id.tvMerk);
            tvHarga = itemView.findViewById(R.id.tvHarga);
            tvStok = itemView.findViewById(R.id.tvStok);
            btnKeranjang = itemView.findViewById(R.id.btnKeranjang);
        }
    }
}