package com.example.dienthoai_ios.Interface_retrofit;

import com.example.dienthoai_ios.DTO.DTO_SanPham;
import com.example.dienthoai_ios.DTO.DTO_properties;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SanPhamInterface {
    @GET("getlistsp")
    Call<List<DTO_SanPham>> lay_danh_sach ();
    @GET("getlistsold")
    Call<List<DTO_SanPham>> lay_ban_chay(@Query("limit") int limit);
    @GET("getproperties/{idproduct}")
    Call<List<DTO_properties>> getproperties(@Path("idproduct") String idproduct);

}
