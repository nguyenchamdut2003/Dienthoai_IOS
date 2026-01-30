package com.example.dienthoai_ios.Interface_retrofit;
import com.example.dienthoai_ios.DTO.LoginUser;
import com.example.dienthoai_ios.DTO.ProfileDTO;
import com.example.dienthoai_ios.DTO.SignUpUser;
import com.example.dienthoai_ios.DTO.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserInterface {
    @POST("login")
    Call<LoginUser> login(@Body User user);

    @POST("reg")
    Call<SignUpUser> sign_up(@Body User objT);

    @PUT("regapp/{id_user}")
    Call<User> udate_role(@Path("id_user") String id_user,@Body User objT);
    @GET("fUser/{id_user}")
    Call<User> findUser(@Path("id_user") String id_user);
    @GET("profile/{id_user}")
    Call<ProfileDTO> getUsere(@Path("id_user") String id_user);
    @PUT("uprofile/{id}")
    Call<ProfileDTO> updateUserField(@Path("id") String id_user, @Body ProfileDTO updatedProfile);

    @POST("postprofile")
    Call<ProfileDTO> postUserField(@Body ProfileDTO dto);
}
