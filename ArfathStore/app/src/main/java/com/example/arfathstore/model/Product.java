package com.example.arfathstore.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Product implements Parcelable {
    private String kode;
    private String merk;
    private double hargajual;
    private int stok;
    private int view;
    private String foto;
    private String deskripsi;
    private String kategori;
    private int totalOrders;

    // Constructor
    public Product(String kode, String merk, String kategori, double hargajual, int stok, String foto) {
        this.kode = kode;
        this.merk = merk;
        this.kategori = kategori;
        this.hargajual = hargajual;
        this.stok = stok;
        this.foto = foto;
        this.totalOrders = totalOrders;
    }

    // Parcelable implementation
    protected Product(Parcel in) {
        kode = in.readString();
        merk = in.readString();
        kategori = in.readString();
        hargajual = in.readDouble();
        stok = in.readInt();
        foto = in.readString();
        deskripsi = in.readString();
        view = in.readInt();
        totalOrders = in.readInt();
    }

    public static final Creator<Product> CREATOR = new Creator<Product>() {
        @Override
        public Product createFromParcel(Parcel in) {
            return new Product(in);
        }

        @Override
        public Product[] newArray(int size) {
            return new Product[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(kode);
        dest.writeString(merk);
        dest.writeString(kategori);
        dest.writeDouble(hargajual);
        dest.writeInt(stok);
        dest.writeString(foto);
        dest.writeString(deskripsi);
        dest.writeInt(view);
        dest.writeInt(totalOrders);
    }

    // Getter methods
    public int getView() {
        return view;
    }
    public String getKategori() {
        return kategori;
    }

    public void setView(int view) {
        this.view = view;
    }
    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }
    public String getKode() {
        return kode;
    }

    public String getMerk() {
        return merk;
    }

    public double getHargaJual() {
        return hargajual;
    }

    public int getStok() {
        return stok;
    }

    public String getFoto() {
        return foto;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    // Setter methods
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }
}