package com.example.dienthoai_ios.controller;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_Address;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.DTO.DTO_billdetail;
import com.example.dienthoai_ios.DTO.DTO_idbill;
import com.example.dienthoai_ios.DTO.DTO_properties;
import com.example.dienthoai_ios.DTO.DTO_thanhtoan;
import com.example.dienthoai_ios.DTO.ProfileDTO;
import com.example.dienthoai_ios.Interface_retrofit.Bill_interface;
import com.example.dienthoai_ios.Interface_retrofit.Billdentail_Interfece;
import com.example.dienthoai_ios.Interface_retrofit.Thanhtoan_interface;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.List;
import java.util.ArrayList;


public class Bill_controller {
    private static final String TAG = "addbill";
    static String url = API.URL;
    static final String BASE_URL_properties = url + "/product/";
    static final String BASE_URL_BILL = url + "/bill/";
    static final String BASE_URL_CARTORDER = url + "/bill/";
    static final String BASE_URL_Thanhtoan = url + "/thanhtoan/";
    Context mContext;
    DTO_idbill dtoIdbill;
    String bienhoten,  biendiachi,  bienphone;
    // Constructor để khởi tạo context và base URL
    public Bill_controller(Context context) {
        this.mContext = context;
    }
    public void Addbill(DTO_Bill dtoBill) {
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_CARTORDER)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        Bill_interface billInterface = retrofit.create(Bill_interface.class);
        Call<DTO_Bill> objCall = billInterface.addbill(dtoBill);

        objCall.enqueue(new Callback<DTO_Bill>() {
            @Override
            public void onResponse(Call<DTO_Bill> call, Response<DTO_Bill> response) {
                if (response.isSuccessful()) {
                    // Sử dụng mContext để hiển thị Toast
                    DTO_Bill result = response.body();
                    dtoIdbill = new DTO_idbill();
                    dtoIdbill.set_id(result.get_id());
                    String title = "Thông báo mua hàng";
                    String msg = "Mua hàng thành công, hãy kiểm tra lại đơn hàng";
                    Dialogthongbao.showSuccessDialog((Activity) mContext, title, msg);
                } else {
                    Log.d(TAG, "nguyen1: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<DTO_Bill> call, Throwable t) {
                // Sử dụng mContext để hiển thị thông báo lỗi
                Toast.makeText(mContext, "Lỗi: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    public void databilldetail(ArrayList<String> listidproduct, ArrayList<String> listidcartForItem, ArrayList<Integer> listamout, ArrayList<String> listsize, ArrayList<Integer> listtotalpayment, String idshop){
        int size = Math.min(listidproduct.size(),Math.min(listidcartForItem.size(), Math.min(listamout.size(), Math.min(listsize.size(), listtotalpayment.size()))));
        Cart_controller cartController = new Cart_controller(mContext);
        for (int i = 0; i < size; i++) {
            String idProduct = listidproduct.get(i);
            int amount = listamout.get(i);
            String sizeValue = listsize.get(i);
            int totalPayment = listtotalpayment.get(i);
            String idcart = listidcartForItem.get(i);
            cartController.DeleteCartorder(idcart);
            if (idshop.equals(dtoIdbill.getId_shop())){
                DTO_billdetail dtoBilldetail = new DTO_billdetail();
                dtoBilldetail.setAmount(amount);
                dtoBilldetail.setSize(sizeValue);
                dtoBilldetail.setTotalPayment(totalPayment);
                dtoBilldetail.setId_product(idProduct);

                Addbilldetail(dtoBilldetail);
            }
        }
    }
    public void Addbilldetail(DTO_billdetail dtoBill) {
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_CARTORDER)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        Billdentail_Interfece billInterface = retrofit.create(Billdentail_Interfece.class);
        Call<DTO_billdetail> objCall = billInterface.addbilldetail(dtoBill);

        objCall.enqueue(new Callback<DTO_billdetail>() {
            @Override
            public void onResponse(Call<DTO_billdetail> call, Response<DTO_billdetail> response) {
                if (response.isSuccessful()) {
                    // Sử dụng mContext để hiển thị Toast

                } else {
                    Log.d(TAG, "nguyen1: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<DTO_billdetail> call, Throwable t) {
                // Sử dụng mContext để hiển thị thông báo lỗi
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    public void AddThanhtoan(DTO_thanhtoan dtoThanhtoan, ApiAddThanhtoan apiAddThanhtoan){
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_Thanhtoan)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        Thanhtoan_interface thanhtoanInterface = retrofit.create(Thanhtoan_interface.class);
        Call<DTO_thanhtoan> objCall = thanhtoanInterface.Addthanhtoan(dtoThanhtoan);

        objCall.enqueue(new Callback<DTO_thanhtoan>() {
            @Override
            public void onResponse(Call<DTO_thanhtoan> call, Response<DTO_thanhtoan> response) {
                if (apiAddThanhtoan != null) {
                    if (response.isSuccessful()) {
                        apiAddThanhtoan.onApiAddThanhtoan(response.body());
                    }
                }
            }

            @Override
            public void onFailure(Call<DTO_thanhtoan> call, Throwable t) {
                // Sử dụng mContext để hiển thị thông báo lỗi
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    public interface ApiAddThanhtoan {
        void onApiAddThanhtoan(DTO_thanhtoan profileDTO);
    }
    public void Add_address(DTO_Address dtoAddress, ApiAddress apiAddress){
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_Thanhtoan)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        Thanhtoan_interface thanhtoanInterface = retrofit.create(Thanhtoan_interface.class);
        Call<DTO_Address> objCall = thanhtoanInterface.Add_address(dtoAddress);

        objCall.enqueue(new Callback<DTO_Address>() {
            @Override
            public void onResponse(Call<DTO_Address> call, Response<DTO_Address> response) {
                if (response.isSuccessful()) {
                    if (apiAddress != null) {
                        if (response.isSuccessful()) {
                            apiAddress.onApiAddress(response.body());
                        }
                    }
                } else {
                    Log.d(TAG, "ADdres thất bại: ");
                }
            }

            @Override
            public void onFailure(Call<DTO_Address> call, Throwable t) {
                // Sử dụng mContext để hiển thị thông báo lỗi
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    public interface ApiAddress {
        void onApiAddress(DTO_Address dtoAddress);
    }
    public void Getidaddress(String id, ApiResponseCallback callback){
        Gson gson = new GsonBuilder().setLenient().create();

        // Create a new object from HttpLoggingInterceptor
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Add Interceptor to HttpClient
        OkHttpClient client = new OkHttpClient.Builder()
                .readTimeout(20, TimeUnit.SECONDS)
                .connectTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(interceptor).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_Thanhtoan)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client) // Set HttpClient to be used by Retrofit
                .build();

        // sử dụng interface
        Thanhtoan_interface billDetailDTO = retrofit.create(Thanhtoan_interface.class);

        // tạo đối tượng
        Call<ProfileDTO> objCall = billDetailDTO.getidaddress(id);
        objCall.enqueue(new Callback<ProfileDTO>() {
            @Override
            public void onResponse(Call<ProfileDTO> call, Response<ProfileDTO> response) {
                if (callback != null) {
                    if (response.isSuccessful()) {
                        callback.onApiGetidaddress(response.body());
                    } else {

                    }
                }
            }

            @Override
            public void onFailure(Call<ProfileDTO> call, Throwable t) {
                Log.d(TAG, "onFailure: " + t);
            }
        });
    }
    public interface ApiResponseCallback {
        void onApiGetidaddress(ProfileDTO profileDTO);
    }
    public void UpdateProduct(String idproduct, DTO_properties dtoProperties){
        //Tạo đối tượng chuyển đổi kiểu dữ liệu
        Gson gson = new GsonBuilder().setLenient().create();
        //Tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_CARTORDER)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        // Khởi  tạo interface
        Bill_interface userInterface = retrofit.create(Bill_interface.class);
        // Tạo Call
        Call<DTO_properties> objCall = userInterface.updateProduct(idproduct, dtoProperties);
        // Thực hiện gửi dữ liệu lên server
        objCall.enqueue(new Callback<DTO_properties>() {
            @Override
            public void onResponse(Call<DTO_properties> call, Response<DTO_properties> response) {
                // kết quả server trả về ở đây
                if (response.isSuccessful()) {

                } else {
                    Log.e(TAG, response.message());
                }
            }
            @Override
            public void onFailure(Call<DTO_properties> call, Throwable t) {
                // nếu xảy ra lỗi sẽ thông báo ở đây

                Log.e(TAG, t.getLocalizedMessage());
            }
        });
    }
    // ==== GỌI API /bill/user/:idUser ====
    // ==== GỌI API /bill/user/:idUser ====
    public void getBillsByUser(String idUser, ApiGetBills callback) {
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL_BILL)   // BASE_URL_BILL = API.URL + "/bill/"
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        Bill_interface billInterface = retrofit.create(Bill_interface.class);

        // đảm bảo không có khoảng trắng thừa
        String cleanId = idUser != null ? idUser.trim() : "";
        Log.d("Bill_controller", "getBillsByUser() idUser = " + cleanId);

        Call<List<BillDTO>> call = billInterface.getBillsByUser(cleanId);

        call.enqueue(new Callback<List<BillDTO>>() {
            @Override
            public void onResponse(Call<List<BillDTO>> call, Response<List<BillDTO>> response) {
                Log.d("Bill_controller", "HTTP code = " + response.code()
                        + " url = " + call.request().url());

                if (response.isSuccessful()) {
                    List<BillDTO> list = response.body();
                    int size = (list != null) ? list.size() : 0;
                    Log.d("Bill_controller", "getBillsByUser OK, size = " + size);

                    if (list != null) {
                        for (BillDTO b : list) {
                            Log.d("Bill_controller",
                                    "billId=" + b.get_id() + " status=" + b.getStatus());
                        }
                    }

                    if (callback != null) callback.onResult(list);
                } else {
                    Log.d("Bill_controller", "getBillsByUser ERROR: " + response.message());
                    if (callback != null) callback.onResult(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<List<BillDTO>> call, Throwable t) {
                Log.d("Bill_controller", "getBillsByUser FAIL: " + t.getLocalizedMessage());
                if (callback != null) callback.onResult(new ArrayList<>());
            }
        });
    }

    // ==== CALLBACK LẤY DANH SÁCH BILL ====
    public interface ApiGetBills {
        void onResult(List<BillDTO> listBill);
    }
}
