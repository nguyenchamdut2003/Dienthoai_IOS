package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;

public class DTO_billdetail {
    @SerializedName("_id")
    String _id;

    int amount, totalPayment;
    String id_product, size;

    public DTO_billdetail() {
    }

    public DTO_billdetail(String _id, int amount, int totalPayment, String id_product, String size) {
        this.amount = amount;
        this.totalPayment = totalPayment;
        this.id_product = id_product;
        this.size = size;
        this._id = _id;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(int totalPayment) {
        this.totalPayment = totalPayment;
    }

    public String getId_product() {
        return id_product;
    }

    public void setId_product(String id_product) {
        this.id_product = id_product;
    }
}
