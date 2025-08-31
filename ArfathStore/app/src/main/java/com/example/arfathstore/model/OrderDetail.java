package com.example.arfathstore.model;

public class OrderDetail {
    private String kodeBrg;
    private double hargaJual;
    private int qty;
    private double bayar;


    // Getters and setters
    public String getKodeBrg() { return kodeBrg; }
    public void setKodeBrg(String kodeBrg) { this.kodeBrg = kodeBrg; }
    public double getHargaJual() { return hargaJual; }
    public void setHargaJual(double hargaJual) { this.hargaJual = hargaJual; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
    public double getBayar() { return bayar; }
    public void setBayar(double bayar) { this.bayar = bayar; }
}