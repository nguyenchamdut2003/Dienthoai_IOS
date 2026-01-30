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
import com.example.dienthoai_ios.DTO.CartOrderDTO;
import com.example.dienthoai_ios.DTO.ItemImageDTO;
import com.example.dienthoai_ios.R;

import java.text.DecimalFormat;
import java.util.List;

public class AdapterCheckoutCart extends RecyclerView.Adapter<AdapterCheckoutCart.ItemViewHolder> {

    private List<CartOrderDTO> list;
    private Context context;

    public AdapterCheckoutCart(List<CartOrderDTO> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cartorder, parent, false); // Tái dùng layout item_cartorder
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        CartOrderDTO order = list.get(position);
        if (order == null) return;

        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");

        if (order.getDtoSanPham().getListImage() != null && !order.getDtoSanPham().getListImage().isEmpty()) {
            ItemImageDTO firstImage = order.getDtoSanPham().getListImage().get(0);
            String imageUrl = firstImage.getImage();
            Glide.with(context)
                    .load(imageUrl)
                    .error(R.drawable.image)
                    .placeholder(R.drawable.image)
                    .centerCrop()
                    .into(holder.imgproduct);
        }

        holder.tvnamepro.setText(order.getDtoSanPham().getNameproduct());
        holder.tvsize.setText("Size: " + order.getProperties_id());
        holder.tvprice.setText(decimalFormat.format(order.getDtoSanPham().getPrice()) + " VND");
        holder.tvsoluong.setText(String.valueOf(order.getAmount()));

        // Ẩn checkbox và nút xóa trên màn thanh toán
        holder.cbkcart.setVisibility(View.GONE);
        holder.tv_xoa.setVisibility(View.GONE);
        holder.imgcong.setVisibility(View.GONE);
        holder.imgtru.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        ImageView imgproduct, imgcong, imgtru;
        TextView tvnamepro, tvsize, tvprice, tv_xoa, tvsoluong;
        android.widget.CheckBox cbkcart;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgproduct = itemView.findViewById(R.id.img_product);
            tvnamepro = itemView.findViewById(R.id.tvname_product);
            tvprice = itemView.findViewById(R.id.tvprice_product);
            tvsize = itemView.findViewById(R.id.tvsize_product);
            imgtru = itemView.findViewById(R.id.imgtru);
            imgcong = itemView.findViewById(R.id.imgcong);
            tvsoluong = itemView.findViewById(R.id.tv_soluong);
            cbkcart = itemView.findViewById(R.id.cbk_cart);
            tv_xoa = itemView.findViewById(R.id.tv_xoa);
        }
    }
}
