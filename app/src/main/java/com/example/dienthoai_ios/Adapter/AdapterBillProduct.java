package com.example.dienthoai_ios.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dienthoai_ios.DTO.BillDetailDTO;
import com.example.dienthoai_ios.R;

import java.util.List;

public class AdapterBillProduct extends RecyclerView.Adapter<AdapterBillProduct.ProductViewHolder> {

    private Context context;
    private List<BillDetailDTO> list;

    public AdapterBillProduct(Context context, List<BillDetailDTO> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill_detail_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        BillDetailDTO item = list.get(position);
        if (item == null) return;
        holder.tvNameProduct.setText("Sản phẩm: " + item.getDtoSanPham().getNameproduct());

        holder.tvSizeAmount.setText("Size: " + item.getSize()
                + "  |  SL: " + item.getAmount());

        holder.tvPriceLine.setText("Thành tiền: " + item.getTotalPayment() + " VND");

        // LOAD ẢNH (Glide hoặc Picasso)
        Glide.with(context)
                .load(item.getDtoSanPham().getImage())
                .into(holder.imgProduct);

    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvNameProduct, tvSizeAmount, tvPriceLine;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct    = itemView.findViewById(R.id.img_product);
            tvNameProduct = itemView.findViewById(R.id.tv_name_product);
            tvSizeAmount  = itemView.findViewById(R.id.tv_size_amount);
            tvPriceLine   = itemView.findViewById(R.id.tv_price_line);
        }
    }
}
