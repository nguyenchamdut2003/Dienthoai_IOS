package com.example.dienthoai_ios.Activity;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Adapter.Adapter_ImageList;
import com.example.dienthoai_ios.Adapter.Adapter_properties;
import com.example.dienthoai_ios.DTO.CartOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_CartOrder;
import com.example.dienthoai_ios.DTO.DTO_properties;
import com.example.dienthoai_ios.DTO.ItemImageDTO;
import com.example.dienthoai_ios.Interface_retrofit.CartOrderInterface;
import com.example.dienthoai_ios.R;
import com.example.dienthoai_ios.controller.Cart_controller;
import com.example.dienthoai_ios.controller.Dialog_mualai;
import com.example.dienthoai_ios.controller.Dialogthongbao;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Chitietsanpham extends AppCompatActivity {
    static String url = API.URL;
    static final String BASE_URL_properties = url + "/product/";
    static final String BASE_URL_CARTORDER = url + "/bill/";
    static final String BASE_URL_CMTS = url +"/comments/";
    static String TAG = "chitietsp";
    ImageView img_backsp, img_pro, img_favorite, img_chat, img_themgiohang;
    TextView tv_price, tv_name,tv_slcmts ,tv_nameShop, tv_diachiShop ,tvSlSPShop, tv_noidung, tv_muahang,tvcheckshop, id_bought;
    String idproduct, nameproduct, imageproduct, aboutproduct, id_shop, time_product, id_category,stringsize, listImageJson;
    Dialog fullScreenDialog;
    int priceproduct, slkho;
    boolean isMyFavorite = false;
    long startTime = System.currentTimeMillis();
    long elapsedTime;
    static String id;
    // Thêm biến cho RecyclerView
    private RecyclerView rvImageList;
    private Adapter_ImageList adapterImageList;
    RecyclerView rcv_bl;
    String iduser;
    List<ItemImageDTO> listImage;
    ArrayList<DTO_properties> listsize = new ArrayList<>();
    Adapter_properties adapterProperties;
    String checkcart;
    String nameShop,diachiShop,soluongSPShop;

    Dialog dialog;
    TableLayout tblcheck;
    int sold;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chitietsanpham);


        SharedPreferences sharedPreferences = this.getSharedPreferences("User", this.MODE_PRIVATE);
        id = sharedPreferences.getString("id", "");
        showDialog();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        Handler handler = new Handler(Looper.getMainLooper());
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                Intent intent = getIntent();
                idproduct = intent.getStringExtra("id_product");
                nameproduct = intent.getStringExtra("name");
                priceproduct = intent.getIntExtra("price", 0);
                slkho = intent.getIntExtra("slkho", 0);
                imageproduct = intent.getStringExtra("image");
                aboutproduct = intent.getStringExtra("about");
                time_product = intent.getStringExtra("time_product");
                // Lấy chuỗi JSON từ Intent
                listImageJson = intent.getStringExtra("listImage");
                sold = intent.getIntExtra("sold", 0);
                // Chuyển chuỗi JSON thành danh sách đối tượng
                listImage = new Gson().fromJson(listImageJson,
                        new TypeToken<List<ItemImageDTO>>() {}.getType());
                // Lấy chuỗi JSON từ Intent
                stringsize = intent.getStringExtra("listsize");
                // Khởi tạo và thiết lập RecyclerView
                rvImageList = findViewById(R.id.rvImageList);
                adapterImageList = new Adapter_ImageList(listImage);
                rvImageList.setAdapter(adapterImageList);
                rvImageList.setLayoutManager(new LinearLayoutManager(Chitietsanpham.this, LinearLayoutManager.HORIZONTAL, false));

                // Sử dụng PagerSnapHelper để giảm thời gian dừng lại
                PagerSnapHelper snapHelper = new PagerSnapHelper();
                snapHelper.attachToRecyclerView(rvImageList);
                }
        });
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                //cong viec background viet o day
                Anhxa();
                try {
                    Log.e(TAG, "run12: " + elapsedTime);
                    Thread.sleep(1999);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                //tuong tac voi giao dien
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        fullScreenDialog.dismiss();
                        // Tiến hành tải và hiển thị ảnh từ URL bằng Glide
                        if (!TextUtils.isEmpty(imageproduct)) {
                            Glide.with(getApplicationContext())
                                    .load(imageproduct)
                                    .error(R.drawable.image)
                                    .placeholder(R.drawable.image)
                                    .centerCrop()
                                    .into(img_pro);
                        } else {
                            // Xử lý khi imageproduct là rỗng hoặc null
                        }
                        tv_name.setText(" " + nameproduct + " ");
                        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
                        tv_price.setText("" + decimalFormat.format(priceproduct));
                        tv_noidung.setText(aboutproduct);
                        id_bought.setText(""+sold);
                        img_backsp.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                finish();
                            }
                        });
                        img_themgiohang.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if ("".equals(id)){
                                    new AlertDialog.Builder(Chitietsanpham.this).setTitle("Thông báo ứng dụng!!")
                                            .setMessage("Bạn cần đăng nhập để mua hàng")
                                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    startActivity(new Intent(Chitietsanpham.this, LoginActivity.class));
                                                    dialogInterface.dismiss();
                                                }
                                            }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    dialogInterface.dismiss();
                                                }
                                            }).show();
                                }else {
                                    dialog =  new Dialog(Chitietsanpham.this);
                                    dialogaddcart(dialog,priceproduct,  slkho,stringsize, listImage);
                                }
                            }
                        });
                        tv_muahang.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if ("".equals(id)){
                                    new AlertDialog.Builder(Chitietsanpham.this).setTitle("Thông báo ứng dụng!!")
                                            .setMessage("Bạn cần đăng nhập để mua hàng")
                                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    startActivity(new Intent(Chitietsanpham.this, LoginActivity.class));
                                                    dialogInterface.dismiss();
                                                }
                                            }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    dialogInterface.dismiss();
                                                }
                                            }).show();
                                }else {
                                    dialog =  new Dialog(Chitietsanpham.this);
                                    Dialog_mualai.dialogmualai(Chitietsanpham.this,id,idproduct, dialog, priceproduct,slkho, stringsize
                                            , listImage, listsize, adapterProperties, nameproduct);

                                    Toast.makeText(Chitietsanpham.this, "Sản phẩm đã được mua", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                });
            }
        });
    }

    public void Anhxa() {
        tv_price = findViewById(R.id.tv_price);
        tv_name = findViewById(R.id.tv_name);
        img_favorite = findViewById(R.id.img_favorite);
        img_backsp = findViewById(R.id.img_backsp);
        img_chat = findViewById(R.id.img_chat);
        rcv_bl = findViewById(R.id.rcv_bl);
        tv_slcmts = findViewById(R.id.tv_slcmts);
        img_themgiohang = findViewById(R.id.img_themgiohang);
        tv_noidung = findViewById(R.id.tv_noidung);
        tv_muahang = findViewById(R.id.tv_muahang);
        tblcheck = findViewById(R.id.tblcheck);
        tvcheckshop = findViewById(R.id.tvcheckshop);
        id_bought = findViewById(R.id.id_bought);
    }
    public void showDialog() {
        fullScreenDialog = new Dialog(Chitietsanpham.this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        fullScreenDialog.setContentView(R.layout.dialog_load_chi_tiet_product);
        TextView tv_name = fullScreenDialog.findViewById(R.id.tv_name);
        TextView id_daban = fullScreenDialog.findViewById(R.id.id_daban);
        LinearLayout id_li = fullScreenDialog.findViewById(R.id.id_li);
        TextView tv_product = fullScreenDialog.findViewById(R.id.tv_product);
        ImageView img_backsp = fullScreenDialog.findViewById(R.id.img_backsp);
        Animation mAnimation = new AlphaAnimation(1, 0);
        mAnimation.setDuration(900);
        mAnimation.setRepeatCount(Animation.INFINITE);
        mAnimation.setRepeatMode(Animation.REVERSE);
        tv_name.startAnimation(mAnimation);
        id_daban.startAnimation(mAnimation);
        id_li.startAnimation(mAnimation);
        tv_product.startAnimation(mAnimation);
        img_backsp.startAnimation(mAnimation);
        Window window = fullScreenDialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(window.getAttributes());
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
            layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(layoutParams);
        }
        fullScreenDialog.show();
    }
    public void CheckAddCart(String id, String idproduct, int priceproduct, String selectedNameProperties){
        // tạo gson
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
                .baseUrl(BASE_URL_CARTORDER)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client) // Set HttpClient to be used by Retrofit
                .build();

        // sử dụng interface
        CartOrderInterface cartOrderInterface = retrofit.create(CartOrderInterface.class);

        // tạo đối tượng
        Call<CartOrderDTO> objCall = cartOrderInterface.checkaddcart(this.idproduct);
        objCall.enqueue(new Callback<CartOrderDTO>() {
            @Override
            public void onResponse(Call<CartOrderDTO> call, Response<CartOrderDTO> response) {
                if (response.isSuccessful()) {
                    CartOrderDTO cartOrderDTO = response.body();
                    if (cartOrderDTO == null){
                        Cart_controller cartController = new Cart_controller(Chitietsanpham.this);
                        if (selectedNameProperties != null) {

                            DTO_CartOrder cartOrder = new DTO_CartOrder();
                            cartOrder.setId_user(id);
                            cartOrder.setProduct_id(idproduct);
                            cartOrder.setTotalPayment(priceproduct);
                            cartOrder.setAmount(1);
                            cartOrder.setProperties_id(selectedNameProperties);

                            cartController.AddCart(cartOrder);
                        }else {
                            String title = "Thông báo giỏ hàng";
                            String msg = "Bạn phải chọn kích thước";
                            Dialogthongbao.showSuccessDialog(Chitietsanpham.this, title, msg);
                        }
                    } else {
                        if (cartOrderDTO.getId_user().equals(id)){
                            String title = "Thông báo giỏ hàng";
                            String msg = "Sản phầm đã có trong của hàng";
                            Dialogthongbao.showSuccessDialog(Chitietsanpham.this, title, msg);
                        }else {
                            Cart_controller cartController = new Cart_controller(Chitietsanpham.this);
                            if (selectedNameProperties != null) {

                                DTO_CartOrder cartOrder = new DTO_CartOrder();
                                cartOrder.setId_user(id);
                                cartOrder.setProduct_id(idproduct);
                                cartOrder.setTotalPayment(priceproduct);
                                cartOrder.setAmount(1);
                                cartOrder.setProperties_id(selectedNameProperties);

                                cartController.AddCart(cartOrder);
                            }else {
                                String title = "Thông báo giỏ hàng";
                                String msg = "Bạn phải chọn kích thước";
                                Dialogthongbao.showSuccessDialog(Chitietsanpham.this, title, msg);
                            }
                        }

                    }
                } else {
                    Toast.makeText(Chitietsanpham.this,
                            "Không lấy được dữ liệu" + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CartOrderDTO> call, Throwable t) {
                Log.d(TAG, "onFailure: " + t);
            }
        });

    }
    public void dialogaddcart(Dialog dialog,int priceproduct, int slkho,String stringsize ,List<ItemImageDTO> listImage){
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_addcart);

        Window window = dialog.getWindow();
        WindowManager.LayoutParams layoutParams = window.getAttributes();

        // Hiển thị giá sản phẩm
        TextView tvgiasp = dialog.findViewById(R.id.tv_giasp);
        tvgiasp.setText(priceproduct + " VNĐ");

        // Hiển thị số lượng sản phẩm
        TextView tvslkho = dialog.findViewById(R.id.tv_slkho);
        tvslkho.setText("Số lượng: " + slkho);

        // Hiển thị image sản phẩm
        ImageView imgsp = dialog.findViewById(R.id.imgproduct);

        ItemImageDTO firstImage = listImage.get(0);
        String imageUrl = firstImage.getImage();
            // Tiến hành tải và hiển thị ảnh từ URL bằng Glide
        Glide.with(this)
                .load(imageUrl)
                .error(R.drawable.image)
                .placeholder(R.drawable.image)
                .centerCrop()
                .into(imgsp);

        //Hiển thị danh sách size
        RecyclerView rcv_properties = dialog.findViewById(R.id.rc_size);

        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<DTO_properties>>() {}.getType();
            List<DTO_properties> myObjects = gson.fromJson(stringsize, listType);
            // Kiểm tra NULL trước khi sử dụng
            if (rcv_properties != null) {
                listsize.clear();
                rcv_properties.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                listsize.addAll(myObjects);
                adapterProperties = new Adapter_properties(listsize, this);
                rcv_properties.setAdapter(adapterProperties);
                adapterProperties.notifyDataSetChanged();
            } else {
                // Xử lý rcv_properties là NULL
            }
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            // Xử lý ngoại lệ khi có vấn đề với cú pháp JSON
        }

        //thêm vào giỏ hàng
        Button btnaddcart = dialog.findViewById(R.id.btndialog_addcart);
        btnaddcart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String selectedNameProperties = adapterProperties.getSelectedNameProperties();
                CheckAddCart(id,idproduct, priceproduct, selectedNameProperties);
            }
        });

        // Chiều rộng full màn hình
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        // Chiều cao theo dialog màn hình
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;

        // Đặt vị trí của dialog ở phía dưới cùng của màn hình
        layoutParams.gravity = Gravity.BOTTOM;

        window.setAttributes(layoutParams);
        window.setBackgroundDrawableResource(android.R.color.transparent);

        dialog.show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        dialog = null;
        super.onDestroy();
    }


}