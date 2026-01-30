package com.example.dienthoai_ios.Activity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Adapter.AdapterCartorder;
import com.example.dienthoai_ios.DTO.CartOrderDTO;
import com.example.dienthoai_ios.DTO.TotalPriceManager;
import com.example.dienthoai_ios.R;
import com.example.dienthoai_ios.controller.Cart_controller;
import com.example.dienthoai_ios.controller.Dialogthongbao;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartOrderActivity extends AppCompatActivity implements AdapterCartorder.OnclickCheck {
    static String url = API.URL;
    static final String BASE_URL = url +"/bill/";
    String TAG = "cartorderactivity";
    RecyclerView recyclerView;
    ImageView img_back;
    TextView tvtongtien;
    Button btnbuynow;
    private TotalPriceManager totalPriceManager;
    ArrayList<String> totalPriceManagerListcart = new ArrayList<>();
    LinearLayout noProductMessage;
    CheckBox cbkSelectAll;
    String id;
    ProgressBar loadingProgressBar;
    SwipeRefreshLayout setOnRefreshListener;
    List<CartOrderDTO> list;
    AdapterCartorder adapterCartorder;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart_order);
        Anhxa();
        totalPriceManager = TotalPriceManager.getInstance();

        //Đặt lại listcart thành rỗng
        ArrayList<String> listcart = new ArrayList<>();
        TotalPriceManager.getInstance().setListcart(listcart);
        //Đặt lại TotalOrderPrice thành rỗng
        int resertgia = 0;
        TotalPriceManager.getInstance().setTotalOrderPrice(resertgia);

        SharedPreferences sharedPreferences = this.getSharedPreferences("User", this.MODE_PRIVATE);
        id = sharedPreferences.getString("id","");

        list = new ArrayList<>();
        adapterCartorder = new AdapterCartorder(list, this, this);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        recyclerView.setAdapter(adapterCartorder);
        adapterCartorder.notifyDataSetChanged();
        getlistcaroder();

        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        btnbuynow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                // 1. Lấy danh sách idcart đã được tick từ TotalPriceManager
                totalPriceManagerListcart = totalPriceManager.getListcart();

                if (totalPriceManagerListcart == null || totalPriceManagerListcart.isEmpty()) {
                    String title = "Thông báo giỏ hàng";
                    String message = "Bạn chưa chọn sản phẩm nào!";
                    Dialogthongbao.showSuccessDialog(CartOrderActivity.this, title, message);
                    return;
                }

                // 2. Duyệt list CartOrderDTO để lấy ra những item đã chọn
                ArrayList<CartOrderDTO> selectedItems = new ArrayList<>();
                for (CartOrderDTO order : list) {
                    if (totalPriceManagerListcart.contains(order.get_id())) {
                        selectedItems.add(order);
                    }
                }

                if (selectedItems.isEmpty()) {
                    String title = "Thông báo giỏ hàng";
                    String message = "Bạn chưa chọn sản phẩm nào!";
                    Dialogthongbao.showSuccessDialog(CartOrderActivity.this, title, message);
                    return;
                }

                // 3. Tổng tiền đã có trong TotalPriceManager
                int totalAmount = (int) TotalPriceManager.getInstance().getTotalOrderPrice();

                // 4. Chuyển selectedItems thành JSON để truyền qua Intent
                com.google.gson.Gson gson = new com.google.gson.Gson();
                String jsonSelectedItems = gson.toJson(selectedItems);

                android.content.Intent intent = new android.content.Intent(CartOrderActivity.this, CartCheckoutActivity.class);
                intent.putExtra("selected_items", jsonSelectedItems);
                intent.putExtra("total_amount", totalAmount);
                intent.putExtra("id_user", id);  // id user lấy từ SharedPreferences ở trên

                startActivity(intent);
            }
        });

        setOnRefreshListener.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchData();
            }
        });
        reloadBillList();


    }

    public void Anhxa(){
        recyclerView = findViewById(R.id.rcv_cart);
        img_back = findViewById(R.id.id_back);
        tvtongtien = findViewById(R.id.tv_tongtien);
        btnbuynow = findViewById(R.id.btn_buynow);
        noProductMessage = findViewById(R.id.noProductMessage);
        cbkSelectAll = findViewById(R.id.cbkcart);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        setOnRefreshListener = findViewById(R.id.restartbill);
    }

    public void reloadBillList() {
        loadingProgressBar.setVisibility(View.VISIBLE); // Hiển thị ProgressBar trước khi tải dữ liệu
    }
    private void fetchData() {
        // Kết thúc quá trình làm mới
        setOnRefreshListener.setRefreshing(false);
        getlistcaroder();
    }
    public void getlistcaroder(){
    if (id != null && !id.isEmpty()) {
        Cart_controller cartController = new Cart_controller(this);
        cartController.getcaroder_iduser(id, new Cart_controller.Apigetcaroder() {
            @Override
            public void onApigetcaroder(List<CartOrderDTO> dtoCartOrder) {
                list.clear();
                if (dtoCartOrder != null && !dtoCartOrder.isEmpty()) {
                    list.addAll(dtoCartOrder);
                    recyclerView.setVisibility(View.VISIBLE);
                    noProductMessage.setVisibility(View.GONE);
                    // DỪNG LOADING ở đây
                    loadingProgressBar.setVisibility(View.GONE);
                    setOnRefreshListener.setRefreshing(false);
                } else {
                    recyclerView.setVisibility(View.GONE);
                    noProductMessage.setVisibility(View.VISIBLE);
                    // DỪNG LOADING ở đây
                    loadingProgressBar.setVisibility(View.GONE);
                    setOnRefreshListener.setRefreshing(false);
                }

                adapterCartorder.notifyDataSetChanged();
            }
        });
    }
}
    @Override
    public void onCheckboxTrue() {
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        double tt = totalPriceManager.getTotalOrderPrice();
        Log.d("listcart+++++", "onCheckboxTrue: " + totalPriceManager.getListcart());
        tvtongtien.setText(decimalFormat.format(tt) + " VND");
    }
    @Override
    public void onCheckboxFalse() {
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        double tt = totalPriceManager.getTotalOrderPrice();
        Log.d("listcart------", "onCheckboxFalse: " + totalPriceManager.getListcart());
        tvtongtien.setText(decimalFormat.format(tt) + " VND");
    }
    @Override
    public void onClickXoa(String idcart){
        new AlertDialog.Builder(CartOrderActivity.this)
                .setTitle("Thông Báo")
                .setMessage("Bạn có muôn xóa sản phẩm này khỏi giỏ hàng không ?")
                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Cart_controller cartController = new Cart_controller(CartOrderActivity.this);
                        cartController.chonDeleteCartorder(idcart);
                        // Thông báo về sự thay đổi trong danh sách
                        if (CartOrderActivity.this instanceof CartOrderActivity) {
                            ((CartOrderActivity) CartOrderActivity.this).onResume();
                        }
                    }
                })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }
    @Override
    protected void onResume() {
        super.onResume();
    }
}