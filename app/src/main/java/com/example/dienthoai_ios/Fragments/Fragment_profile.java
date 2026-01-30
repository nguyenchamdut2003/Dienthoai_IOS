package com.example.dienthoai_ios.Fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Activity.LoginActivity;
import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillOrderDTO;
import com.example.dienthoai_ios.MainActivity;
import com.example.dienthoai_ios.R;
import android.view.View;
import android.widget.TextView;
import android.widget.RelativeLayout;

import com.example.dienthoai_ios.controller.Bill_controller;
import com.example.dienthoai_ios.DTO.DTO_Bill;

import java.util.ArrayList;
import java.util.List;


public class Fragment_profile extends Fragment {
    private TextView tv_fullname;
    String username_u;
    static String id;
    static String url = API.URL;
    static final String BASE_URL = url +"/user/api/";
    private AppCompatButton appCompatButton;
    // badge
    private TextView tvBadgeAll, tvBadgeWait, tvBadgePickup, tvBadgeShipping, tvBadgeReview;
    // layout trạng thái
    private RelativeLayout rlXacNhan, rlLayHang, rlDangGiao, rlHoanThanh;
    public Fragment_profile() {
    }

    public static Fragment_profile newInstance(){
        Fragment_profile fragmentProfile = new Fragment_profile();
        return fragmentProfile;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View viewok = inflater.inflate(R.layout.fragment_profile, container, false);

        return viewok;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        appCompatButton = view.findViewById(R.id.btn_login_profile);
        tv_fullname = view.findViewById(R.id.tv_fullname_profile);

        // badge
        tvBadgeAll      = view.findViewById(R.id.tv_badge_all_order);
        tvBadgeWait     = view.findViewById(R.id.tv_badge_wait);
        tvBadgePickup   = view.findViewById(R.id.tv_badge_pickup);
        tvBadgeShipping = view.findViewById(R.id.tv_badge_shipping);
        tvBadgeReview   = view.findViewById(R.id.tv_badge_review);

        // layout trạng thái
        rlXacNhan   = view.findViewById(R.id.rl_xacnhandon);
        rlLayHang   = view.findViewById(R.id.rl_layhang);
        rlDangGiao  = view.findViewById(R.id.rl_danggiao);
        rlHoanThanh = view.findViewById(R.id.rl_hoanthanh);

        appCompatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivity(intent);
            }
        });

        SharedPreferences sharedPreferences = getContext().getSharedPreferences("User", getContext().MODE_PRIVATE);
        username_u = sharedPreferences.getString("fullname","");
        id = sharedPreferences.getString("id", "");
        tv_fullname.setText(username_u);

        if (!id.equalsIgnoreCase("")) {
            appCompatButton.setText("Sign Out");
            appCompatButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    sharedPreferences.edit().clear().commit();
                    startActivity(new Intent(getContext(), MainActivity.class));
                }
            });
            // ✅ ĐÃ LOGIN: load badge đơn hàng
            loadBillBadges(id);
        } else {
            appCompatButton.setText("Sign In");
            appCompatButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(getActivity(),LoginActivity.class));
                }
            });
        }
        // Click vào dòng "Đơn hàng" -> mở danh sách tất cả đơn (bạn tạo OrderListActivity sau)
        TextView donhangRow = view.findViewById(R.id.donhangmua);
        donhangRow.setOnClickListener(v -> openOrderList("ALL"));

        // Click từng trạng thái
        rlXacNhan.setOnClickListener(v -> openOrderList("Wait"));
        rlLayHang.setOnClickListener(v -> openOrderList("Pickup"));
        rlDangGiao.setOnClickListener(v -> openOrderList("Shipping"));
        rlHoanThanh.setOnClickListener(v -> openOrderList("Review")); // ví dụ: đơn đã giao nhưng chưa đánh giá
    }
    private void openOrderList(String statusFilter) {
        if (getContext() == null) return;

        Intent intent = new Intent(getContext(), com.example.dienthoai_ios.Activity.OrderListActivity.class);
        intent.putExtra("status_filter", statusFilter);   // "ALL", "Wait", "Pickup", "Shipping", "Review"
        startActivity(intent);
    }



    private void loadBillBadges(String idUser) {
        if (getContext() == null) return;

        Bill_controller billController = new Bill_controller(getContext());
        billController.getBillsByUser(idUser, new Bill_controller.ApiGetBills() {
            @Override
            public void onResult(List<BillDTO> listBill) {
                if (listBill == null) listBill = new ArrayList<>();

                int countAll      = listBill.size();
                int countWait     = 0; // Chờ xác nhận
                int countPickup   = 0; // Lấy hàng
                int countShipping = 0; // Đang giao
                int countReview   = 0; // Đánh giá

                for (BillDTO bill : listBill) {
                    if (bill.getStatus() == null) continue;
                    switch (bill.getStatus()) {   // nhớ status trong Mongo của bạn phải trùng
                        case "Wait":
                            countWait++;
                            break;
                        case "Pickup":
                            countPickup++;
                            break;
                        case "Shipping":
                            countShipping++;
                            break;
                        case "Review":
                            countReview++;
                            break;
                        default:
                            break;
                    }
                }

                setBadge(tvBadgeAll,      countAll);
                setBadge(tvBadgeWait,     countWait);
                setBadge(tvBadgePickup,   countPickup);
                setBadge(tvBadgeShipping, countShipping);
                setBadge(tvBadgeReview,   countReview);
            }
        });
    }

    private void setBadge(TextView tv, int count) {
        if (tv == null) return;
        if (count > 0) {
            tv.setVisibility(View.VISIBLE);
            tv.setText(String.valueOf(count));
        } else {
            tv.setVisibility(View.GONE);
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        if (id != null && !id.isEmpty()) {
            loadBillBadges(id);
        }
    }

}
