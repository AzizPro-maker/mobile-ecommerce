package com.example.arfathstore.model;

import java.util.List;

public class Order {
    private int transId;
    private String tglOrder;
    private String alamatKirim;
    private String kota;
    private String provinsi;
    private double subtotal;
    private double ongkir;
    private double totalBayar;
    private int metodebayar;
    private String buktibayar;
    private String lamakirim;
    private int status;
    private List<OrderDetail> details;

    // Getters and setters
    public int getTransId() { return transId; }
    public void setTransId(int transId) { this.transId = transId; }
    public String getTglOrder() { return tglOrder; }
    public void setTglOrder(String tglOrder) { this.tglOrder = tglOrder; }
    public String getAlamatKirim() { return alamatKirim; }
    public void setAlamatKirim(String alamatKirim) { this.alamatKirim = alamatKirim; }
    public String getKota() { return kota; }
    public void setKota(String kota) { this.kota = kota; }
    public String getProvinsi() { return provinsi; }
    public void setProvinsi(String provinsi) { this.provinsi = provinsi; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getOngkir() { return ongkir; }
    public void setOngkir(double ongkir) { this.ongkir = ongkir; }
    public double getTotalBayar() { return totalBayar; }
    public void setTotalBayar(double totalBayar) { this.totalBayar = totalBayar; }
    public int getMetodeBayar() { return metodebayar; }
    public void setMetodeBayar(int metodebayar) { this.metodebayar = metodebayar; }
    public String getLamakirim() { return lamakirim; }
    public void setLamakirim(String lamakirim) { this.lamakirim = lamakirim; }
    public String getBuktibayar() { return buktibayar; }
    public void setBuktibayar(String buktibayar) { this.buktibayar = buktibayar; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public List<OrderDetail> getDetails() { return details; }
    public void setDetails(List<OrderDetail> details) { this.details = details; }
}