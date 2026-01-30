package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ItemImageDTO implements Serializable {
    @SerializedName("image")
    String image;
    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public ItemImageDTO(String image) {
        this.image = image;
    }

    public ItemImageDTO() {
    }
}
