package com.example.dienthoai_ios.Activity;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dienthoai_ios.Adapter.AdapterBillProduct;
import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillDetailDTO;
import com.example.dienthoai_ios.R;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class BillDetailActivity extends AppCompatActivity {

    ImageView imgBack;
    TextView tvStatus, tvTimeStart, tvTimeEnd;
    TextView tvAddressName, tvAddressPhone, tvAddressDetail;
    TextView tvPaymentMethod, tvPaymentAmount, tvTotalPayment;
    RecyclerView rcvBillProducts;
    AdapterBillProduct adapterBillProduct;
    List<BillDetailDTO> listDetails = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        AnhXa();

        imgBack.setOnClickListener(v -> onBackPressed());

        String billJson = getIntent().getStringExtra("bill_data");
        if (billJson != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<BillDTO>(){}.getType();
            BillDTO bill = gson.fromJson(billJson, type);
            bindBillToUI(bill);
        }
    }

    private void AnhXa() {
        imgBack          = findViewById(R.id.img_back);
        tvStatus         = findViewById(R.id.tv_status);
        tvTimeStart      = findViewById(R.id.tv_time_start);
        tvTimeEnd        = findViewById(R.id.tv_time_end);

        tvAddressName    = findViewById(R.id.tv_address_name);
        tvAddressPhone   = findViewById(R.id.tv_address_phone);
        tvAddressDetail  = findViewById(R.id.tv_address_detail);

        tvPaymentMethod  = findViewById(R.id.tv_payment_method);
        tvPaymentAmount  = findViewById(R.id.tv_payment_amount);
        tvTotalPayment   = findViewById(R.id.tv_total_payment);

        rcvBillProducts  = findViewById(R.id.rcv_bill_products);
        rcvBillProducts.setLayoutManager(new LinearLayoutManager(this));
    }

    private void bindBillToUI(BillDTO bill) {
        if (bill == null) return;

        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");

        // STATUS + TIME
        tvStatus.setText("Trạng thái: " + bill.getStatus());
        tvTimeStart.setText("Thời gian đặt: " + bill.getTimestart());
        if (bill.getTimeend() != null && !bill.getTimeend().isEmpty()) {
            tvTimeEnd.setText("Hoàn thành: " + bill.getTimeend());
        } else {
            tvTimeEnd.setText("Hoàn thành: Đang chờ");
        }
        // ĐỊA CHỈ
        if (bill.getAddress() != null) {
            tvAddressName.setText("Họ tên: " + bill.getAddress().getFullname());
            tvAddressPhone.setText("SĐT: " + bill.getAddress().getPhone());
            tvAddressDetail.setText("Địa chỉ: " + bill.getAddress().getAddress());
        } else {
            tvAddressName.setText("Họ tên: --");
            tvAddressPhone.setText("SĐT: --");
            tvAddressDetail.setText("Địa chỉ: --");
        }

        // THANH TOÁN
        if (bill.getThanhtoan() != null) {
            tvPaymentMethod.setText("Hình thức: " + bill.getThanhtoan().getVnp_CardType());
            tvPaymentAmount.setText("Đã thanh toán: " +
                    decimalFormat.format(Integer.parseInt(bill.getThanhtoan().getVnp_Amount())) + " VND");
        } else {
            tvPaymentMethod.setText("Hình thức: --");
            tvPaymentAmount.setText("Đã thanh toán: 0 VND");
        }


        tvTotalPayment.setText(decimalFormat.format(bill.getTotalPayment()) + " VND");

        // DANH SÁCH SẢN PHẨM TRONG BILL
        if (bill.getListbilldetais() != null) {
            listDetails = bill.getListbilldetais();
        } else {
            listDetails = new ArrayList<>();
        }

        adapterBillProduct = new AdapterBillProduct(this, listDetails);
        rcvBillProducts.setAdapter(adapterBillProduct);
    }
}
