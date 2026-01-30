package com.example.dienthoai_ios.Interface_retrofit;

import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.DTO.DTO_properties;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface Bill_interface {
    @POST("addbill")
    Call<DTO_Bill> addbill(@Body DTO_Bill dtoBill);
    @PUT("upstatusbill/{id}")
    Call<DTO_Bill> upstatusbill(@Path("id")String id, @Body DTO_Bill dtoBill);
    @POST("upsoluongproduct")
    Call<Void> Upsoluongproduct(@Body List<String> idList);
    @POST("upproducts/{id}")
    Call<DTO_properties> updateProduct(@Path("id") String productId, @Body DTO_properties updateRequest);
    // Lấy danh sách bill theo user
    @GET("user/{id}")
    Call<List<BillDTO>> getBillsByUser(@Path("id") String idUser);
}
