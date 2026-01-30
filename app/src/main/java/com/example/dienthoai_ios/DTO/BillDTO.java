package com.example.dienthoai_ios.DTO;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class BillDTO {
    @SerializedName("_id")
    String _id;
    @SerializedName("id_user")
    User user;
    @SerializedName("id_address")
    DTO_Address address;

    @SerializedName("listbilldetais")
    ArrayList<BillDetailDTO> listbilldetais;
    @SerializedName("id_thanhtoan")
    DTO_thanhtoan thanhtoan;
    String timestart, timeend, status, ma_voucher, discount;
    int totalPayment;

    public BillDTO() {
    }

    public BillDTO(String _id, User user, DTO_Address address, ArrayList<BillDetailDTO> listbilldetais, DTO_thanhtoan thanhtoan, String timestart, String timeend, String status, String ma_voucher, String discount, int totalPayment) {
        this._id = _id;
        this.user = user;
        this.address = address;
        this.listbilldetais = listbilldetais;
        this.thanhtoan = thanhtoan;
        this.timestart = timestart;
        this.timeend = timeend;
        this.status = status;
        this.ma_voucher = ma_voucher;
        this.discount = discount;
        this.totalPayment = totalPayment;
    }

    public ArrayList<BillDetailDTO> getListbilldetais() {
        return listbilldetais;
    }

    public void setListbilldetais(ArrayList<BillDetailDTO> listbilldetais) {
        this.listbilldetais = listbilldetais;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public DTO_thanhtoan getThanhtoan() {
        return thanhtoan;
    }

    public void setThanhtoan(DTO_thanhtoan thanhtoan) {
        this.thanhtoan = thanhtoan;
    }

    public DTO_Address getAddress() {
        return address;
    }

    public void setAddress(DTO_Address address) {
        this.address = address;
    }

    public String get_id() {
        return _id;
    }

    public void set_id(String _id) {
        this._id = _id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    public String getTimestart() {
        return timestart;
    }

    public void setTimestart(String timestart) {
        this.timestart = timestart;
    }

    public String getTimeend() {
        return timeend;
    }

    public void setTimeend(String timeend) {
        this.timeend = timeend;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMa_voucher() {
        return ma_voucher;
    }

    public void setMa_voucher(String ma_voucher) {
        this.ma_voucher = ma_voucher;
    }

    public int getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(int totalPayment) {
        this.totalPayment = totalPayment;
    }
}
