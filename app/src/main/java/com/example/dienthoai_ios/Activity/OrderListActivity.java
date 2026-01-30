package com.example.dienthoai_ios.Activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_Bill;
import com.example.dienthoai_ios.R;
import com.example.dienthoai_ios.controller.Bill_controller;
import com.example.dienthoai_ios.Adapter.OrderListAdapter;
import java.util.ArrayList;
import java.util.List;

public class OrderListActivity extends AppCompatActivity {

    private RecyclerView rcvOrders;
    private ImageView imgBack;
    private TextView tvTitle;
    private OrderListAdapter adapter;
    private List<BillDTO> listBill = new ArrayList<>();

    private String statusFilter = "ALL";   // ALL, Wait, Pickup, Shipping, Review
    private String idUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_list);

        rcvOrders = findViewById(R.id.rcv_orders);
        imgBack = findViewById(R.id.img_back);
        tvTitle = findViewById(R.id.tv_title);

        statusFilter = getIntent().getStringExtra("status_filter");
        if (statusFilter == null) statusFilter = "ALL";

        switch (statusFilter) {
            case "Wait":
                tvTitle.setText("Đơn chờ xác nhận");
                break;
            case "Pickup":
                tvTitle.setText("Đơn chờ lấy hàng");
                break;
            case "Shipping":
                tvTitle.setText("Đơn đang giao");
                break;
            case "Review":
                tvTitle.setText("Đơn đánh giá");
                break;
            default:
                tvTitle.setText("Tất cả đơn hàng");
                break;
        }

        imgBack.setOnClickListener(v -> onBackPressed());

        adapter = new OrderListAdapter(listBill, this);
        rcvOrders.setLayoutManager(new LinearLayoutManager(this));
        rcvOrders.setAdapter(adapter);

        SharedPreferences sharedPreferences = getSharedPreferences("User", MODE_PRIVATE);
        idUser = sharedPreferences.getString("id", "");

        if (idUser != null && !idUser.isEmpty()) {
            loadOrders();
        }
    }

    private void loadOrders() {
        Bill_controller billController = new Bill_controller(this);
        billController.getBillsByUser(idUser, new Bill_controller.ApiGetBills() {
            @Override
            public void onResult(List<BillDTO> bills) {
                listBill.clear();
                if (bills != null) {
                    // Lọc theo status
                    for (BillDTO bill : bills) {
                        if (statusFilter.equals("ALL")) {
                            listBill.add(bill);
                        } else if (statusFilter.equals(bill.getStatus())) {
                            listBill.add(bill);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }
}
