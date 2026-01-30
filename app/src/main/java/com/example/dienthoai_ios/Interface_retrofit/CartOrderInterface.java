package com.example.dienthoai_ios.Interface_retrofit;

import com.example.dienthoai_ios.DTO.CartOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_CartOrder;
import com.example.dienthoai_ios.DTO.DTO_buynow;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface CartOrderInterface {
    @GET("getidCartOder/{id}")
    Call<List<CartOrderDTO>> getidCartOder(@Path("id") String id);
    @GET("getusercartorder/{id}")
    Call<List<CartOrderDTO>> getusercartorder(@Path("id") String id);
    @POST("addcart")
    Call<DTO_CartOrder> addcart(@Body DTO_CartOrder objT);
    @PUT("updatecart/{id}")
    Call<CartOrderDTO> updatecart(@Path("id") String id, @Body CartOrderDTO objT);

    @DELETE("deletecart/{id}")
    Call<CartOrderDTO> deletecart(@Path("id") String id);
    @POST("checkaddcart/{id}")
    Call<CartOrderDTO> checkaddcart(@Path("id") String id);

    @GET("getShop/{id}")
    Call<List<DTO_buynow>> getShopBuynow(@Path("id") String id);

}
