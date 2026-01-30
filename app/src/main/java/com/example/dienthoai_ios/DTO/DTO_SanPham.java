package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class DTO_SanPham implements Serializable {
    @SerializedName("_id")
    String id;
    String nameproduct,image,description,time_product;
    int price,amount,sold;

    String size;
    boolean status;
    List<ItemImageDTO> listImage;

    List<DTO_properties> listProp;

    public DTO_SanPham(String id, String nameproduct, String image, String description, String time_product, int price, int amount, int sold, String size, boolean status, List<ItemImageDTO> listImage, List<DTO_properties> listProp) {
        this.id = id;
        this.nameproduct = nameproduct;
        this.image = image;
        this.description = description;
        this.time_product = time_product;
        this.price = price;
        this.amount = amount;
        this.sold = sold;
        this.size = size;
        this.status = status;
        this.listImage = listImage;
        this.listProp = listProp;
    }

    public int getSold() {
        return sold;
    }

    public void setSold(int sold) {
        this.sold = sold;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public List<DTO_properties> getListProp() {
        return listProp;
    }

    public void setListProp(List<DTO_properties> listProp) {
        this.listProp = listProp;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public DTO_SanPham() {
    }

    public List<ItemImageDTO> getListImage() {
        return listImage;
    }

    public void setListImage(List<ItemImageDTO> listImage) {
        this.listImage = listImage;
    }

    public String getTime_product() {
        return time_product;
    }

    public void setTime_product(String time_product) {
        this.time_product = time_product;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNameproduct() {
        return nameproduct;
    }

    public void setNameproduct(String nameproduct) {
        this.nameproduct = nameproduct;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}

