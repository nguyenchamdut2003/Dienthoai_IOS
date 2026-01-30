package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;

public class CartOrderDTO {
    String _id,id_user;
    @SerializedName("product_id")
    DTO_SanPham dtoSanPham;
    int amount, totalPayment;

    String properties_id;

    public CartOrderDTO() {
    }

    public CartOrderDTO(String _id, String id_user, DTO_SanPham dtoSanPham, int amount, int totalPayment, String properties_id) {
        this._id = _id;
        this.id_user = id_user;
        this.dtoSanPham = dtoSanPham;
        this.amount = amount;
        this.totalPayment = totalPayment;
        this.properties_id = properties_id;
    }

    public int getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(int totalPayment) {
        this.totalPayment = totalPayment;
    }

    public String getId_user() {
        return id_user;
    }

    public void setId_user(String id_user) {
        this.id_user = id_user;
    }

    public DTO_SanPham getDtoSanPham() {
        return dtoSanPham;
    }

    public void setDtoSanPham(DTO_SanPham dtoSanPham) {
        this.dtoSanPham = dtoSanPham;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getProperties_id() {
        return properties_id;
    }

    public void setProperties_id(String properties_id) {
        this.properties_id = properties_id;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String id_cart) {
        this._id = id_cart;
    }
}
