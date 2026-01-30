package com.example.dienthoai_ios.Interface_retrofit;
import com.example.dienthoai_ios.DTO.DTO_Address;
import com.example.dienthoai_ios.DTO.DTO_thanhtoan;
import com.example.dienthoai_ios.DTO.ProfileDTO;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface Thanhtoan_interface {
    @POST("Addthanhtoan")
    Call<DTO_thanhtoan> Addthanhtoan(@Body DTO_thanhtoan dtoThanhtoan);
    @GET("getidaddress/{id}")
    Call<ProfileDTO> getidaddress(@Path("id") String id);
    @POST("Add_address")
    Call<DTO_Address> Add_address(@Body DTO_Address dtoAddress);
}
