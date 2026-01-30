package com.example.dienthoai_ios.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dienthoai_ios.Activity.BillDetailActivity;
import com.example.dienthoai_ios.DTO.BillDTO;
import com.example.dienthoai_ios.DTO.BillDetailDTO;
import com.example.dienthoai_ios.DTO.BillOrderDTO;
import com.example.dienthoai_ios.DTO.DTO_SanPham; // nếu có
import com.example.dienthoai_ios.R;
import com.google.gson.Gson;

import java.text.DecimalFormat;
import java.util.List;

public class OrderListAdapter extends RecyclerView.Adapter<OrderListAdapter.OrderViewHolder> {

    private List<BillDTO> list;
    private Context context;
    private DecimalFormat decimalFormat = new DecimalFormat("###,###,###");

    public OrderListAdapter(List<BillDTO> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        BillDTO bill = list.get(position);
        if (bill == null) return;

        // Tag + Title đơn
        holder.tvTagOrder.setText("Đơn hàng");
        // Lấy 6 ký tự cuối của _id cho gọn
        if (bill.get_id() != null && bill.get_id().length() > 6) {
            holder.tvOrderTitle.setText("Đơn hàng #" +
                    bill.get_id().substring(bill.get_id().length() - 6));
        } else {
            holder.tvOrderTitle.setText("Đơn hàng");
        }

        // Trạng thái hiển thị tiếng Việt
        holder.tvOrderStatus.setText(convertStatusText(bill.getStatus()));

        // Thời gian
        holder.tvOrderTime.setText(bill.getTimestart());

        // Tổng tiền
        holder.tvTotalPayment.setText(decimalFormat.format(bill.getTotalPayment()) + "đ");

        // Lấy billdetail đầu tiên để hiển thị (sản phẩm tiêu biểu)
        if (bill.getListbilldetais() != null && !bill.getListbilldetais().isEmpty()) {
            BillDetailDTO first = bill.getListbilldetais().get(0);

            holder.tvOrderQuantity.setText("x" + first.getAmount());
            holder.tvPriceEach.setText(decimalFormat.format(first.getTotalPayment()) + "đ");

            // Nếu bạn có populate product trong DTO_billdetail (id_product là object)
            DTO_SanPham product = first.getDtoSanPham();
            if (product != null) {
                holder.tvProductName.setText(product.getNameproduct());
                Glide.with(context)
                        .load(product.getImage())
                        .placeholder(R.drawable.image)
                        .error(R.drawable.image)
                        .into(holder.imgProduct);
            } else {
                holder.tvProductName.setText("Sản phẩm");
                holder.imgProduct.setImageResource(R.drawable.image);
            }
        } else {
            holder.tvProductName.setText("Sản phẩm");
            holder.tvOrderQuantity.setText("x1");
            holder.tvPriceEach.setText("");
            holder.imgProduct.setImageResource(R.drawable.image);
        }

        // CLICK ITEM → MỞ BILL DETAIL
        holder.itemView.setOnClickListener(v -> {
            Gson gson = new Gson();
            String billJson = gson.toJson(bill);
            Log.d("BILL_JSON", "billJson = " + billJson);

            Intent intent = new Intent(context, BillDetailActivity.class);
            intent.putExtra("bill_data", billJson);
            context.startActivity(intent);
        });

        // Ngày đảm bảo nhận hàng – tạm thời dùng luôn timestart, bạn tự tính thêm nếu muốn
        holder.tvDeliveryDate.setText("Ngày đảm bảo nhận hàng: " + bill.getTimestart());
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTagOrder, tvOrderTitle, tvOrderStatus;
        ImageView imgProduct;
        TextView tvProductName, tvOrderTime, tvOrderQuantity, tvPriceEach;
        TextView tvTotalPayment, tvDeliveryDate;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTagOrder      = itemView.findViewById(R.id.tv_tag_order);
            tvOrderTitle    = itemView.findViewById(R.id.tv_order_title);
            tvOrderStatus   = itemView.findViewById(R.id.tv_order_status);
            imgProduct      = itemView.findViewById(R.id.img_product);
            tvProductName   = itemView.findViewById(R.id.tv_product_name);
            tvOrderTime     = itemView.findViewById(R.id.tv_order_time);
            tvOrderQuantity = itemView.findViewById(R.id.tv_order_quantity);
            tvPriceEach     = itemView.findViewById(R.id.tv_price_each);
            tvTotalPayment  = itemView.findViewById(R.id.tv_total_payment);
            tvDeliveryDate  = itemView.findViewById(R.id.tv_delivery_date);
        }
    }

    private String convertStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "Wait":
                return "Chờ xác nhận";
            case "Pickup":
                return "Chờ lấy hàng";
            case "Shipping":
                return "Đang giao";
            case "Review":
                return "Đánh giá";
            default:
                return status;
        }
    }
}
