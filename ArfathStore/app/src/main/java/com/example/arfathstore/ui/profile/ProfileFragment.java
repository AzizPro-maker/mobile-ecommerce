package com.example.arfathstore.ui.profile;

import static android.content.Context.MODE_PRIVATE;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.arfathstore.Config;
import com.example.arfathstore.R;
import com.example.arfathstore.auth.ForgotPasswordActivity;
import com.example.arfathstore.auth.LoginActivity;
import com.example.arfathstore.network.VolleyMultipartRequest;
import com.example.arfathstore.ui.checkout.OrderHistoryActivity;

import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {
    private TextView tvName, tvEmail, tvAddress, tvCity, tvProvince, tvPostalCode, tvPhone;
    private Button btnEditProfile, btnContactUs, btnLogout, btnGantiPassword;
    private ImageView btnImgPilih;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvAddress = view.findViewById(R.id.tvAddress);
        tvCity = view.findViewById(R.id.tvCity);
        tvProvince = view.findViewById(R.id.tvProvince);
        tvPostalCode = view.findViewById(R.id.tvPostalCode);
        tvPhone = view.findViewById(R.id.tvPhone);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnContactUs = view.findViewById(R.id.btnContactUs);
        btnImgPilih = view.findViewById(R.id.btnImgPilih);
        btnGantiPassword = view.findViewById(R.id.btnGantiPassword);


        // Add this in ProfileFragment.java after initializing other buttons
        Button btnOrderHistory = view.findViewById(R.id.btnOrderHistory);
        btnOrderHistory.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), OrderHistoryActivity.class));
        });
        // Initialize ActivityResultLaunchers
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        try {
                            uploadImage(selectedImageUri);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        openGallery();
                    } else {
                        Toast.makeText(getContext(), "Permission denied", Toast.LENGTH_SHORT).show();
                    }
                });

        // Set click listeners
        btnImgPilih.setOnClickListener(v -> checkPermissionsAndOpenGallery());
        btnEditProfile.setOnClickListener(v -> startActivity(new Intent(getActivity(), EditProfileActivity.class)));
        btnContactUs.setOnClickListener(v -> startActivity(new Intent(getActivity(), ContactUsActivity.class)));
        btnGantiPassword.setOnClickListener(v -> startActivity(new Intent(getActivity(), ForgotPasswordActivity.class)));
        btnLogout.setOnClickListener(v -> logoutUser());

        loadProfileData();
        loadProfileImage();

        return view;
    }

    private void checkPermissionsAndOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ only needs READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else {
            // For older versions
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void uploadImage(Uri imageUri) throws IOException {
        InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, bytesRead);
        }
        byte[] imageBytes = byteArrayOutputStream.toByteArray();

        // Show progress dialog
        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Uploading...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Map<String, String> params = new HashMap<>();
        params.put("email", getEmailFromPrefs());

        Map<String, VolleyMultipartRequest.DataPart> byteData = new HashMap<>();
        byteData.put("imageupload", new VolleyMultipartRequest.DataPart(
                "profile_" + System.currentTimeMillis() + ".jpg",
                imageBytes,
                "image/jpeg"));

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Config.UPLOAD_IMAGE_URL,
                params,
                byteData,
                response -> {
                    progressDialog.dismiss();
                    String responseString = new String(response.data);
                    try {
                        JSONObject jsonObject = new JSONObject(responseString);
                        if (jsonObject.getInt("kode") == 1) {
                            String filename = jsonObject.getString("filename");
                            saveProfileImage(filename);
                            loadProfileImage();
                            Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getContext(), "Upload failed: " + jsonObject.getString("pesan"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Parse error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(getContext(), "Upload error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(requireContext()).add(multipartRequest);
    }

    private void updateUserProfileImage(String filename) {
        String email = getEmailFromPrefs();
        String url = Config.UPDATE_PROFILE_IMAGE_URL;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getInt("result") == 1) {
                            // Simpan juga di SharedPreferences
                            saveProfileImageLocally(filename);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("profile_image", filename);
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(stringRequest);
    }

    private void saveProfileImage(String filename) {
        // Simpan di SharedPreferences
        saveProfileImageLocally(filename);
        // Update di database
        updateUserProfileImage(filename);
    }

    private void saveProfileImageLocally(String filename) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("profile_image", filename);
        editor.apply();
    }

    private void loadProfileImage() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String filename = sharedPreferences.getString("profile_image", "");

        if (!filename.isEmpty()) {
            String imageUrl = Config.BASE_URL + "images/" + filename;
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.userr)
                    .error(R.drawable.userr)
                    .into(btnImgPilih);
        }
    }

    private String getEmailFromPrefs() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        return sharedPreferences.getString("email", "");
    }

    private void logoutUser() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Anda yakin ingin logout?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);

                    // Hapus semua KECUALI profile_image
                    String profileImage = sharedPreferences.getString("profile_image", "");
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear();

                    if (!profileImage.isEmpty()) {
                        editor.putString("profile_image", profileImage);
                    }
                    editor.apply();

                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    requireActivity().finish();
                    Toast.makeText(getContext(), "Anda telah logout", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void loadProfileData() {
        String email = getEmailFromPrefs();
        String url = Config.PROFILE_URL + "?email=" + email;

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getInt("result") == 1) {
                            JSONObject data = jsonObject.getJSONObject("data");
                            tvName.setText(data.getString("nama"));
                            tvEmail.setText(data.getString("email"));
                            tvAddress.setText(data.getString("alamat"));
                            tvCity.setText(data.getString("kota"));
                            tvProvince.setText(data.getString("provinsi"));
                            tvPostalCode.setText(data.getString("kodepos"));
                            tvPhone.setText(data.getString("telp"));

                            // Load profile image jika ada
                            if (data.has("profile_image") && !data.isNull("profile_image")) {
                                String profileImage = data.getString("profile_image");
                                saveProfileImageLocally(profileImage);
                                loadProfileImage();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(requireContext()).add(stringRequest);
    }
}
