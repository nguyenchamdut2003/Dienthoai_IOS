package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;

public class BillDetailDTO {
    @SerializedName("id_product")
    DTO_SanPham dtoSanPham;
    int amount, totalPayment;
    String size;

    public BillDetailDTO() {
    }

    public BillDetailDTO(DTO_SanPham dtoSanPham,int amount, int totalPayment, String size) {
        this.dtoSanPham = dtoSanPham;
        this.amount = amount;
        this.totalPayment = totalPayment;
        this.size = size;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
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

    public int getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(int totalPayment) {
        this.totalPayment = totalPayment;
    }
}
