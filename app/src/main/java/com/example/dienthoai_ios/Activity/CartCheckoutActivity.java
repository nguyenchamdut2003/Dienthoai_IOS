package com.example.dienthoai_ios.Activity;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dienthoai_ios.Adapter.AdapterCheckoutCart;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.DTO.CartOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_Address;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.DTO.DTO_billdetail;
import com.example.dienthoai_ios.DTO.DTO_properties;
import com.example.dienthoai_ios.DTO.DTO_thanhtoan;
import com.example.dienthoai_ios.DTO.ProfileDTO;
import com.example.dienthoai_ios.MainActivity;
import com.example.dienthoai_ios.R;
import com.example.dienthoai_ios.controller.Bill_controller;
import com.example.dienthoai_ios.controller.Dialogthongbao;
import com.example.dienthoai_ios.controller.Mualai_controller;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import java.util.List;
import java.util.UUID;

public class CartCheckoutActivity extends AppCompatActivity {

    static String url = API.URL;
    String TAG = "CartCheckoutActivity";

    // View
    ImageView img_back;
    TextView tv_hoten, tv_sdt, tv_diachi, idchonphuongthuc, tv_tongtien, tv_sua;
    RecyclerView rcv_cart;
    Button btn_buynow;

    // Data
    String idUser;
    String hoten = "", sodienthoai = "", diachi = "", idaddress;
    String checkphuongthuc = null; // "thanhtoansau" hoặc "thanhtoanvnpay"
    String magiamgia = "";         // nếu có voucher bạn tự xử lý thêm
    String idvoucher = "";         // nếu cần

    int totalAmount = 0;
    List<CartOrderDTO> selectedItems = new ArrayList<>();

    Bill_controller billController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart_checkout);

        Anhxa();
        billController = new Bill_controller(this);

        // ===== 1. Nhận dữ liệu từ Intent =====
        Intent intent = getIntent();
        String jsonSelectedItems = intent.getStringExtra("selected_items");
        totalAmount = intent.getIntExtra("total_amount", 0);
        idUser = intent.getStringExtra("id_user");

        if (jsonSelectedItems != null) {
            Type listType = new TypeToken<ArrayList<CartOrderDTO>>() {}.getType();
            selectedItems = new Gson().fromJson(jsonSelectedItems, listType);
        }

        Log.d(TAG, "selectedItems size = " + (selectedItems != null ? selectedItems.size() : 0));
        Log.d(TAG, "totalAmount = " + totalAmount);
        Log.d(TAG, "idUser = " + idUser);

        // ===== 2. Hiển thị danh sách sản phẩm =====
        AdapterCheckoutCart adapter = new AdapterCheckoutCart(selectedItems, this);
        rcv_cart.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        rcv_cart.setAdapter(adapter);

        // ===== 3. Hiển thị tổng tiền =====
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        tv_tongtien.setText(decimalFormat.format(totalAmount) + " VND");

        // ===== 4. Lấy thông tin địa chỉ mặc định =====
        loadDiaChi();

        // ===== 5. Xử lý nút quay lại =====
        img_back.setOnClickListener(v -> onBackPressed());

        // Mở màn Profile để sửa địa chỉ
        tv_sua.setOnClickListener(v -> {
            Intent i = new Intent(CartCheckoutActivity.this, ProfileActivity.class);
            i.putExtra("buynow", "cartcheckout");
            startActivity(i);
        });

        // ===== 6. Chọn phương thức thanh toán =====
        idchonphuongthuc.setOnClickListener(v -> dialogchonthanhtoan());

        // ===== 7. Nút Mua ngay (CHUỖI: AddThanhtoan -> Add_address -> addbilldetail -> addbill) =====
        btn_buynow.setOnClickListener(v -> handleBuyNow());
    }

    private void Anhxa() {
        img_back = findViewById(R.id.id_back);
        tv_hoten = findViewById(R.id.tv_hoten);
        tv_sdt = findViewById(R.id.tv_sdt);
        tv_diachi = findViewById(R.id.tv_diachi);
        idchonphuongthuc = findViewById(R.id.idchonphuongthuc);
        tv_tongtien = findViewById(R.id.tv_tongtien);
        rcv_cart = findViewById(R.id.rcv_cart);
        btn_buynow = findViewById(R.id.btn_buynow);
        tv_sua = findViewById(R.id.tv_sua);
    }

    // ===== Lấy địa chỉ mặc định của user =====
    private void loadDiaChi() {
        billController.Getidaddress(idUser, new Bill_controller.ApiResponseCallback() {
            @Override
            public void onApiGetidaddress(ProfileDTO profileDTO) {
                if (profileDTO != null) {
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

    // ===== Mở dialog chọn phương thức thanh toán =====
    public void dialogchonthanhtoan() {
        Dialog dialog = new Dialog(CartCheckoutActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_chonthanhtoan);

        ImageView icback = dialog.findViewById(R.id.id_back);
        icback.setOnClickListener(view -> dialog.dismiss());

        Button idchon = dialog.findViewById(R.id.id_chon);
        idchon.setOnClickListener(view -> dialog.dismiss());

        RadioGroup radioGroup = dialog.findViewById(R.id.rdo_group);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRadioButton = dialog.findViewById(checkedId);
            int selectedId = radioGroup.getCheckedRadioButtonId();

            if (selectedId == R.id.rdo_thanhtoansau) {
                idchonphuongthuc.setText("Thanh toán khi nhận hàng");
                checkphuongthuc = "thanhtoansau";
            } else if (selectedId == R.id.rdo_thanhtoanVnpay) {
                idchonphuongthuc.setText("Thanh toán VNpay");
                checkphuongthuc = "thanhtoanvnpay";
            }
        });

        Window window = dialog.getWindow();
        WindowManager.LayoutParams layoutParams = window.getAttributes();
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
        window.setAttributes(layoutParams);
        window.setBackgroundDrawableResource(android.R.color.transparent);

        dialog.show();
    }

    // ===== Xử lý CHUỖI khi bấm MUA NGAY =====
    private void handleBuyNow() {
        // 1. Kiểm tra địa chỉ
        if (hoten.equals("") || sodienthoai.equals("") || diachi.equals("")) {
            String tile = "Thông báo mua hàng";
            String msg = "Bạn phải điền đầy đủ địa chỉ";
            Dialogthongbao.showSuccessDialog(CartCheckoutActivity.this, tile, msg);
            return;
        }

        // 2. Kiểm tra phương thức thanh toán
        if (checkphuongthuc == null) {
            String tile = "Thông báo mua hàng";
            String msg = "Bạn phải chọn phương thức thanh toán";
            Dialogthongbao.showSuccessDialog(CartCheckoutActivity.this, tile, msg);
            return;
        }

        // 3. Xử lý theo phương thức (ở đây mình code đầy đủ cho 'thanhtoansau')
        if (checkphuongthuc.equals("thanhtoansau")) {

            // ====== STEP 1: AddThanhtoan ======
            UUID uuid = UUID.randomUUID();
            String vnp_TxnRef = uuid.toString().trim();

            DTO_thanhtoan dtoThanhtoan = new DTO_thanhtoan();
            dtoThanhtoan.setVnp_CardType("Thanh toán khi nhận hàng");
            dtoThanhtoan.setVnp_Amount(String.valueOf(totalAmount));
            dtoThanhtoan.setVnp_TxnRef(vnp_TxnRef);

            billController.AddThanhtoan(dtoThanhtoan, new Bill_controller.ApiAddThanhtoan() {
                @Override
                public void onApiAddThanhtoan(DTO_thanhtoan dtoThanhtoanResult) {

                    // ====== STEP 2: Add_address ======
                    DTO_Address dtoAddress = new DTO_Address();
                    dtoAddress.setAddress(diachi);
                    dtoAddress.setFullname(hoten);
                    dtoAddress.setPhone(sodienthoai);

                    billController.Add_address(dtoAddress, new Bill_controller.ApiAddress() {
                        @Override
                        public void onApiAddress(DTO_Address dto_address) {
                            idaddress = dto_address.get_id();
                            String currentDateTime = getCurrentDateTime();

                            // ====== STEP 3: addbilldetail (tạo MẢNG chi tiết từ selectedItems) ======
                            ArrayList<DTO_billdetail> listBillDetails = new ArrayList<>();
                            for (CartOrderDTO item : selectedItems) {
                                DTO_billdetail detail = new DTO_billdetail();
                                detail.setAmount(item.getAmount());
                                detail.setSize(item.getProperties_id());
                                detail.setId_product(item.getDtoSanPham().getId());

                                int lineTotal = item.getTotalPayment();
                                if (lineTotal == 0) {
                                    lineTotal = item.getAmount() * item.getDtoSanPham().getPrice();
                                }
                                detail.setTotalPayment(lineTotal);

                                listBillDetails.add(detail);
                            }

                            // ====== STEP 4: Addbill (gửi 1 bill có mảng listbilldetais) ======
                            DTO_Bill dtoBill = new DTO_Bill();
                            dtoBill.setId_user(idUser);
                            dtoBill.setId_address(idaddress);
                            dtoBill.setId_thanhtoan(dtoThanhtoanResult.getIdthanhtoan());
                            dtoBill.setStatus("Wait");
                            dtoBill.setTotalPayment(totalAmount);
                            dtoBill.setDiscount(magiamgia);
                            dtoBill.setTimestart(currentDateTime);
                            dtoBill.setTimeend("");

                            // GÁN MẢNG CHI TIẾT
                            dtoBill.setListbilldetais(listBillDetails);

                            // Gọi Mualai_controller để Addbill
                            Mualai_controller mualaiController = new Mualai_controller(CartCheckoutActivity.this);
                            mualaiController.Addbill(dtoBill);

                            // (tuỳ bạn) cập nhật số lượng tồn kho các sản phẩm theo list selectedItems
                            for (CartOrderDTO item : selectedItems) {
                                DTO_properties dtoProperties = new DTO_properties();
                                dtoProperties.setAmount(item.getAmount());
                                dtoProperties.setNameproperties(item.getProperties_id());

                                billController.UpdateProduct(item.getDtoSanPham().getId(), dtoProperties);
                            }

                            // Quay về MainActivity
                            Intent i = new Intent(CartCheckoutActivity.this, MainActivity.class);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i);
                            finish();
                        }
                    });
                }
            });

        } else if (checkphuongthuc.equals("thanhtoanvnpay")) {
            // Ở đây bạn có thể tái sử dụng lại flow VNPay giống MualaiActivity
            String tile = "Thông báo";
            String msg = "Thanh toán VNPay cho giỏ hàng nhiều sản phẩm – bạn có thể tái sử dụng flow MualaiActivity.";
            Dialogthongbao.showSuccessDialog(CartCheckoutActivity.this, tile, msg);
        }
    }

    private String getCurrentDateTime() {
        Date currentDate = Calendar.getInstance().getTime();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return dateFormat.format(currentDate);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load lại địa chỉ nếu từ Profile quay lại
        loadDiaChi();
    }
}
