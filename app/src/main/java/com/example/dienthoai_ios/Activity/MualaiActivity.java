package com.example.dienthoai_ios.Activity;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.bumptech.glide.Glide;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.DTO.DTO_Address;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.DTO.DTO_Wallet;
import com.example.dienthoai_ios.DTO.DTO_properties;
import com.example.dienthoai_ios.DTO.DTO_thanhtoan;
import com.example.dienthoai_ios.DTO.ItemImageDTO;
import com.example.dienthoai_ios.DTO.ProfileDTO;
import com.example.dienthoai_ios.MainActivity;
import com.example.dienthoai_ios.R;
import com.example.dienthoai_ios.ThanhtoanVNpay.DTO_vnpay;
import com.example.dienthoai_ios.ThanhtoanVNpay.Vnpay_Retrofit;
import com.example.dienthoai_ios.ThanhtoanVNpay.WebViewThanhtoan;
import com.example.dienthoai_ios.controller.Bill_controller;
import com.example.dienthoai_ios.controller.Dialogthongbao;
import com.example.dienthoai_ios.controller.Mualai_controller;
import com.example.dienthoai_ios.controller.Wallet_controller;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MualaiActivity extends AppCompatActivity{
    static String url = API.URL;
    static final String BASE_URL_VNPAY = url +"/payment/";
    String TAG = "buynowactivity";
    ImageView img_back, img_product;
    TextView tv_tongtien,idchonphuongthuc,tv_hoten,tv_sdt,tv_diachi,tvname_product,tvsize_product,tv_soluong, tvprice_product
            , tv_tonggia, tv_sua,sogiamgia;
    Button btnbuynow;
    Bill_controller billController = new Bill_controller(this);
    String idproduct, selectedNameProperties, id, nameproduct, listImageJson, checkphuongthuc;
    int priceproduct, amount;
    List<ItemImageDTO> listImage;
    String hoten ="", sodienthoai = "", diachi = "",idaddress;
    CardView cardmagiamgia;
    String magiamgia = "", idvoucher ;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navRunnable;
    public interface OnAddBillCompleteListener {
        void onAddBillComplete();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mualai);
        Anhxa();
        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        //Lấy dữ liệu từ item
        Intent intent = getIntent();
        selectedNameProperties = intent.getStringExtra("selectedNameProperties");
        idproduct = intent.getStringExtra("idproduct");
        amount = Integer.parseInt(intent.getStringExtra("amount"));
        priceproduct = getIntent().getIntExtra("priceproduct", 0);
        nameproduct = intent.getStringExtra("nameproduct");
        listImageJson = intent.getStringExtra("listImage");
        // Chuyển chuỗi JSON thành danh sách đối tượng
        listImage = new Gson().fromJson(listImageJson,
                new TypeToken<List<ItemImageDTO>>() {}.getType());


        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");

        // truyền dữ liệu vào giao diện
        tvname_product.setText(nameproduct);
        tvsize_product.setText("Kích thước: "+selectedNameProperties);
        tv_soluong.setText("Số lượng: "+amount);
        tvprice_product.setText("Giá: "+decimalFormat.format(priceproduct));

        tv_tonggia.setText(decimalFormat.format(amount*priceproduct) + " VND");
        tv_tongtien.setText(decimalFormat.format(amount*priceproduct) + " VND");
        ItemImageDTO firstImage = listImage.get(0);
        String imageUrl = firstImage.getImage();
        // Tiến hành tải và hiển thị ảnh từ URL bằng Glide
        Glide.with(this)
                .load(imageUrl)
                .error(R.drawable.image)
                .placeholder(R.drawable.image)
                .centerCrop()
                .into(img_product);

        SharedPreferences sharedPreferences = this.getSharedPreferences("User", this.MODE_PRIVATE);
        id = sharedPreferences.getString("id","");

        btnbuynow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (hoten.equals("") || sodienthoai.equals("") || diachi.equals("")){
                    String tile = "Thông báo mua hàng";
                    String msg = "Bạn phải chọn điền đầy đủ địa chỉ";
                    Dialogthongbao.showSuccessDialog(MualaiActivity.this,tile, msg);
                }else {
                    if (checkphuongthuc != null) {
                        if (checkphuongthuc.equals("thanhtoansau")) {
                            UUID uuid = UUID.randomUUID();
                            String vnp_TxnRef = uuid.toString().trim();
                            //Thêm vào bảng thanh toán
                            DTO_thanhtoan dtovnpay = new DTO_thanhtoan();
                            dtovnpay.setVnp_CardType("Thanh toán khi nhận hàng");
                            if (magiamgia.equals("")){
                                dtovnpay.setVnp_Amount(String.valueOf(amount*priceproduct));
                            }
                            dtovnpay.setVnp_TxnRef(vnp_TxnRef);
                            Bill_controller billController = new Bill_controller(MualaiActivity.this);
                            billController.AddThanhtoan(dtovnpay, new Bill_controller.ApiAddThanhtoan() {
                                @Override
                                public void onApiAddThanhtoan(DTO_thanhtoan dtoThanhtoan) {
                                    //Thêm vào bảng address
                                    DTO_Address dtoAddress = new DTO_Address();
                                    dtoAddress.setAddress(diachi);
                                    dtoAddress.setFullname(hoten);
                                    dtoAddress.setPhone(sodienthoai);
                                    billController.Add_address(dtoAddress, new Bill_controller.ApiAddress() {
                                        @Override
                                        public void onApiAddress(DTO_Address dto_address) {
                                            idaddress = dto_address.get_id();
                                            //Thêm vào bảng bill
                                            String currentDateTime = getCurrentDateTime();
                                            Mualai_controller mualaiController = new Mualai_controller(MualaiActivity.this);

                                            mualaiController.databilldetail(amount, selectedNameProperties, (amount*priceproduct),idproduct);
                                            mualaiController.setOnAddBillCompleteListener(new OnAddBillCompleteListener() {
                                                @Override
                                                public void onAddBillComplete() {
                                                    // Gọi Addbill khi databilldetail đã hoàn thành
                                                    mualaiController.billaddata(id,idaddress, dtoThanhtoan.getIdthanhtoan(),"Wait",
                                                            amount*priceproduct, magiamgia, currentDateTime, "");

                                                    //sửa số lượng sp
                                                    DTO_properties dtoProperties = new DTO_properties();
                                                    dtoProperties.setAmount(amount);
                                                    dtoProperties.setNameproperties(selectedNameProperties);
                                                    billController.UpdateProduct(idproduct, dtoProperties);

                                                }
                                            });
                                        }
                                    });
                                }
                            });
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    Intent intent = new Intent(MualaiActivity.this, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                }
                            },6000);
                        }
                        if (checkphuongthuc.equals("thanhtoanvnpay")) {
                            DTO_vnpay dtovnpay = new DTO_vnpay();
                            if (magiamgia.equals("")){
                                dtovnpay.setAmount(Double.parseDouble(String.valueOf(amount*priceproduct)));
                            }else {
                                double magiamgiaValue = Double.parseDouble(magiamgia);
                                double result = magiamgiaValue / 100;
                                double dagiamgia = (amount * priceproduct) - ((amount * priceproduct) * result);
                                dtovnpay.setAmount(Double.parseDouble(String.valueOf(dagiamgia)));
                            }
                            dtovnpay.setBankCode("NCB");
                            postthamso(dtovnpay);
                        }
                    }else {
                        String tile = "Thông báo mua hàng";
                        String msg = "Bạn phải chọn phương thức";
                        Dialogthongbao.showSuccessDialog(MualaiActivity.this,tile, msg);
                    }
                }

            }
        });
        idchonphuongthuc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogchonthanhtoan();
            }
        });

        tv_sua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MualaiActivity.this, ProfileActivity.class);
                intent.putExtra("buynow" , "buynow");
                // Start the new activity
                startActivity(intent);
            }
        });

        diachi();
    }
    public void diachi(){
        billController.Getidaddress(id, new Bill_controller.ApiResponseCallback() {
            @Override
            public void onApiGetidaddress(ProfileDTO profileDTO) {
                if (profileDTO != null){
                    hoten = profileDTO.getFullname();
                    sodienthoai = profileDTO.getPhone();
                    diachi = profileDTO.getDiachi();
                    tv_hoten.setText(hoten);
                    tv_sdt.setText(sodienthoai);
                    tv_diachi.setText(diachi);
                }
            }
        });
    }
    private void goHomeWithDelay() {
        // nếu đang có dialog thông báo, nên đóng trước khi điều hướng
        navRunnable = () -> {
            if (isFinishing() || isDestroyed()) return;
            Intent intent = new Intent(MualaiActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // đóng activity hiện tại
        };
        handler.postDelayed(navRunnable, 6000);
    }
    public void Anhxa(){
        img_back = findViewById(R.id.id_back);
        btnbuynow = findViewById(R.id.btn_buynow);
        tv_tongtien = findViewById(R.id.tv_tongtien);
        idchonphuongthuc = findViewById(R.id.idchonphuongthuc);
        tv_hoten = findViewById(R.id.tv_hoten);
        tv_sdt = findViewById(R.id.tv_sdt);
        tv_diachi = findViewById(R.id.tv_diachi);
        tvname_product = findViewById(R.id.tvname_product);
        tvsize_product = findViewById(R.id.tvsize_product);
        tv_soluong = findViewById(R.id.tv_soluong);
        tvprice_product = findViewById(R.id.tvprice_product);
        tv_tonggia = findViewById(R.id.tv_tonggia);
        img_product = findViewById(R.id.img_product);
        tv_sua = findViewById(R.id.tv_sua);
        cardmagiamgia = findViewById(R.id.cardmagiamgia);
        sogiamgia = findViewById(R.id.sogiamgia);
    }
    public void dialogchonthanhtoan(){
        Dialog dialog = new Dialog(MualaiActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_chonthanhtoan);

        //thoát khỏi dialog
        ImageView icback = dialog.findViewById(R.id.id_back);
        icback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        Button idchon = dialog.findViewById(R.id.id_chon);

        idchon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        //Xử lý công việc trong radiogroup
        RadioGroup radioGroup = dialog.findViewById(R.id.rdo_group);
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                // Lấy RadioButton đã chọn
                RadioButton selectedRadioButton = dialog.findViewById(checkedId);

                // Lấy ID của RadioButton đã chọn
                int selectedId = radioGroup.getCheckedRadioButtonId();

                // Xử lý công việc dựa trên ID của RadioButton
                if (selectedId == R.id.rdo_thanhtoansau) {
                    // Xử lý công việc rdo_thanhtoansau
                    idchonphuongthuc.setText("Thanh toán khi nhận hàng");
                    checkphuongthuc = "thanhtoansau";
                } else if (selectedId == R.id.rdo_thanhtoanVnpay) {
                    // Xử lý công việc rdo_thanhtoanVnpay
                    idchonphuongthuc.setText("Thanh toán VNpay");
                    checkphuongthuc = "thanhtoanvnpay";
                }
            }
        });

        Window window = dialog.getWindow();
        WindowManager.LayoutParams layoutParams = window.getAttributes();

        // Chiều rộng full màn hình
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        // Chiều cao full màn hình
        layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;

        window.setAttributes(layoutParams);
        window.setBackgroundDrawableResource(android.R.color.transparent);

        dialog.show();
    }

    public void postthamso(DTO_vnpay objUser){
        //tạo dđối towngj chuyển đổi kiểu dữ liệu
        Gson gson = new GsonBuilder().setLenient().create();
        //Tạo Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl( BASE_URL_VNPAY )
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        //Khởi tạo Interface
        Vnpay_Retrofit userInterface = retrofit.create(Vnpay_Retrofit.class);
        //Tạo Call
        Call<DTO_vnpay> objCall = userInterface.createpaymenturl(objUser);

        //Thực hiệnửi dữ liệu lên server
        objCall.enqueue(new Callback<DTO_vnpay>() {
            @Override
            public void onResponse(Call<DTO_vnpay> call, Response<DTO_vnpay> response) {
                //Kết quẳ server trả về ở đây
                if(response.isSuccessful()){
                    DTO_vnpay dtoVnpay = response.body();
                    Log.d(TAG, "responseData.getData(): "+ dtoVnpay.getDataurl());
                    Intent intent = new Intent(MualaiActivity.this, WebViewThanhtoan.class);
                    intent.putExtra("paymentUrl", dtoVnpay.getDataurl());
                    intent.putExtra("locactivity", "buynowactivity");
                    webViewLauncher.launch(intent);
                }else {
                    Log.d(TAG, "nguyen1: " + response.message());
                }
            }
            @Override
            public void onFailure(Call<DTO_vnpay> call, Throwable t) {
                //Nếu say ra lỗi sẽ thông báo ở đây
                Log.d(TAG, "nguyen2: " + t.getLocalizedMessage());
            }
        });
    }
    private final ActivityResultLauncher<Intent> webViewLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Nhận dữ liệu từ Intent và xử lý ở đây
                    String vnp_Amount = result.getData().getStringExtra("vnp_Amount");
                    String vnp_BankCode = result.getData().getStringExtra("vnp_BankCode");
                    String vnp_BankTranNo = result.getData().getStringExtra("vnp_BankTranNo");
                    String vnp_CardType = result.getData().getStringExtra("vnp_CardType");
                    String vnp_OrderInfo = result.getData().getStringExtra("vnp_OrderInfo");
                    String vnp_PayDate = result.getData().getStringExtra("vnp_PayDate");
                    String vnp_ResponseCode = result.getData().getStringExtra("vnp_ResponseCode");
                    String vnp_TmnCode = result.getData().getStringExtra("vnp_TmnCode");
                    String vnp_TransactionNo = result.getData().getStringExtra("vnp_TransactionNo");
                    String vnp_TransactionStatus = result.getData().getStringExtra("vnp_TransactionStatus");
                    String vnp_TxnRef = result.getData().getStringExtra("vnp_TxnRef");
                    String vnp_SecureHash = result.getData().getStringExtra("vnp_SecureHash");

                    //Thêm vào bảng thanh toán
                    DTO_thanhtoan dtovnpay = new DTO_thanhtoan();
                    dtovnpay.setStatus("NotDisbursed");
                    dtovnpay.setVnp_CardType(vnp_CardType);
                    dtovnpay.setVnp_Amount(String.valueOf(Integer.parseInt(vnp_Amount) /100));
                    dtovnpay.setVnp_BankCode(vnp_BankCode);
                    dtovnpay.setVnp_BankTranNo(vnp_BankTranNo);
                    dtovnpay.setVnp_OrderInfo(vnp_OrderInfo);
                    dtovnpay.setVnp_PayDate(vnp_PayDate);
                    dtovnpay.setVnp_ResponseCode(vnp_ResponseCode);
                    dtovnpay.setVnp_TmnCode(vnp_TmnCode);
                    dtovnpay.setVnp_TransactionNo(vnp_TransactionNo);
                    dtovnpay.setVnp_TransactionStatus(vnp_TransactionStatus);
                    dtovnpay.setVnp_SecureHash(vnp_SecureHash);
                    dtovnpay.setVnp_TxnRef(vnp_TxnRef);
                    Bill_controller billController = new Bill_controller(this);
                    billController.AddThanhtoan(dtovnpay, new Bill_controller.ApiAddThanhtoan() {
                        @Override
                        public void onApiAddThanhtoan(DTO_thanhtoan dtoThanhtoan) {
                            //Thêm vào bảng address
                            DTO_Address dtoAddress = new DTO_Address();
                            dtoAddress.setAddress(diachi);
                            dtoAddress.setFullname(hoten);
                            dtoAddress.setPhone(sodienthoai);
                            billController.Add_address(dtoAddress, new Bill_controller.ApiAddress() {
                                @Override
                                public void onApiAddress(DTO_Address dto_address) {
                                    idaddress = dto_address.get_id();
                                    //Thêm vào bảng bill
                                    String currentDateTime = getCurrentDateTime();
                                    Mualai_controller mualaiController = new Mualai_controller(MualaiActivity.this);

                                    mualaiController.databilldetail(amount, selectedNameProperties, (amount*priceproduct),idproduct);
                                    mualaiController.setOnAddBillCompleteListener(new OnAddBillCompleteListener() {
                                        @Override
                                        public void onAddBillComplete() {
                                            // Gọi Addbill khi databilldetail đã hoàn thành
                                            DTO_Bill dtoBill = new DTO_Bill();
                                            dtoBill.setId_user(id);
                                            dtoBill.setId_address(idaddress);
                                            dtoBill.setId_thanhtoan(dtoThanhtoan.getIdthanhtoan());
                                            dtoBill.setStatus("Wait");
                                            dtoBill.setTotalPayment(amount*priceproduct);
                                            dtoBill.setMa_voucher(idvoucher);
                                            dtoBill.setTimestart(currentDateTime);
                                            dtoBill.setTimeend("");
                                            mualaiController.Addbill(dtoBill);

                                            Wallet_controller walletController = new Wallet_controller(MualaiActivity.this);
                                            DTO_Wallet dtoWallet = new DTO_Wallet();
                                            dtoWallet.setMoney(String.valueOf(Integer.parseInt(vnp_Amount) /100));
                                            walletController.UpWallet(dtoWallet);
                                        }
                                    });
                                }
                            });
                        }
                    });
                    goHomeWithDelay();
                }
            }
    );
    private String getCurrentDateTime() {
        Date currentDate = Calendar.getInstance().getTime();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return dateFormat.format(currentDate);
    }
    @Override
    protected void onResume() {
        super.onResume();
        diachi();
    }
    @Override
    protected void onDestroy() {
        if (navRunnable != null) handler.removeCallbacks(navRunnable);
        super.onDestroy();
    }
}