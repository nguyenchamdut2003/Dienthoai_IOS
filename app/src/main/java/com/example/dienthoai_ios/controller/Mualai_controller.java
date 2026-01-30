package com.example.dienthoai_ios.controller;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Activity.MualaiActivity;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.DTO.DTO_billdetail;
import com.example.dienthoai_ios.DTO.DTO_idbill;
import com.example.dienthoai_ios.Interface_retrofit.Bill_interface;
import com.example.dienthoai_ios.Interface_retrofit.Billdentail_Interfece;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Mualai_controller {
    static String url = API.URL;
    static final String BASE_URL_CARTORDER = url + "/bill/";
    Context context;
    private static final String TAG = "Mualai_controller";
    DTO_idbill dtoIdbill;
    ArrayList<DTO_billdetail> listbilldetais = new ArrayList<>();
    private MualaiActivity.OnAddBillCompleteListener onAddBillCompleteListener;
    public void setOnAddBillCompleteListener(MualaiActivity.OnAddBillCompleteListener listener) {
        this.onAddBillCompleteListener = listener;
    }
    public Mualai_controller(Context context) {
        this.context = context;
    }
    public void billaddata(String id, String idaddress, String idthanhtoan,
                           String statusbill, int totalpaymentbill,
                           String magiamgia, String currentDateTime, String timeend) {

        DTO_Bill dtoBill = new DTO_Bill();
        dtoBill.setId_user(id);
        dtoBill.setId_address(idaddress);
        dtoBill.setId_thanhtoan(idthanhtoan);
        dtoBill.setStatus(statusbill);
        dtoBill.setTotalPayment(totalpaymentbill);
        dtoBill.setDiscount(magiamgia);
        dtoBill.setTimestart(currentDateTime);
        dtoBill.setTimeend(timeend);

        // GÁN CẢ MẢNG billdetail
        dtoBill.setListbilldetais(listbilldetais);

        Addbill(dtoBill);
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
                    Log.d(TAG, "Addbill success");

                    String title = "Thông báo mua hàng";
                    String msg = "Mua hàng thành công, hãy kiểm tra lại đơn hàng";
                    Dialogthongbao.showSuccessDialog((Activity) context, title, msg);

                    // Sau khi tạo bill xong thì clear list để lần sau không dính dữ liệu cũ
                    listbilldetais.clear();

                } else {
                    Log.d(TAG, "Addbill error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<DTO_Bill> call, Throwable t) {
                // Sử dụng mContext để hiển thị thông báo lỗi
                Toast.makeText(context, "Lỗi: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    public void databilldetail(int amount, String selectedNameProperties,
                               int totalPayment, String idproduct) {
        DTO_billdetail dtoBilldetail = new DTO_billdetail();
        dtoBilldetail.setAmount(amount);
        dtoBilldetail.setSize(selectedNameProperties);
        dtoBilldetail.setTotalPayment(totalPayment);
        dtoBilldetail.setId_product(idproduct);

        // Thêm vào danh sách chi tiết của bill
        Addbilldetail(dtoBilldetail);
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

                    DTO_billdetail result = response.body();
                    if (result != null) {
                        // Phòng trường hợp API chỉ trả về _id thì copy thêm các field từ dtoBill
                        if (result.getAmount() == 0)      result.setAmount(dtoBill.getAmount());
                        if (result.getSize() == null)     result.setSize(dtoBill.getSize());
                        if (result.getId_product() == null) result.setId_product(dtoBill.getId_product());
                        if (result.getTotalPayment() == 0) result.setTotalPayment(dtoBill.getTotalPayment());

                        // Thêm billdetail (đã có _id) vào list để gắn vào bill
                        listbilldetais.add(result);
                    }

                    // Báo cho Activity biết là đã xong step Addbilldetail → có thể Addbill
                    if (onAddBillCompleteListener != null) {
                        onAddBillCompleteListener.onAddBillComplete();
                    }

                } else {
                    Log.d(TAG, "Addbilldetail error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<DTO_billdetail> call, Throwable t) {
                Toast.makeText(context, "Lỗi: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Addbilldetail fail: " + t.getLocalizedMessage());
            }
        });
    }

}
