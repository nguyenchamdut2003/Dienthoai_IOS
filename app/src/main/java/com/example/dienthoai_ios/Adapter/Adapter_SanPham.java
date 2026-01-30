package com.example.dienthoai_ios.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Activity.Chitietsanpham;
import com.example.dienthoai_ios.DTO.DTO_SanPham;
import com.example.dienthoai_ios.DTO.ItemImageDTO;
import com.example.dienthoai_ios.R;
import com.google.gson.Gson;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
public class Adapter_SanPham extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    static String url = API.URL;

    List<DTO_SanPham> mlist;
    Context context;

    public Adapter_SanPham( Context context) {
        this.context = context;
    }
    public void setList(List<DTO_SanPham> newList) {
        this.mlist = new ArrayList<>(newList);
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sp, parent, false);

        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        DTO_SanPham sanPham = mlist.get(position);

        ItemViewHolder viewHolder = (ItemViewHolder) holder;
        viewHolder.tv_nameSanPham.setText(sanPham.getNameproduct());
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        viewHolder.tv_gia.setText(""+decimalFormat.format(sanPham.getPrice()));
        int soLuong = sanPham.getSold();
        if (soLuong == 0) {
            viewHolder.tv_soluong.setText("0");
        } else {
            viewHolder.tv_soluong.setText(""+soLuong);
        }

        if (sanPham.getListImage() != null && !sanPham.getListImage().isEmpty()) {
            ItemImageDTO firstImage = sanPham.getListImage().get(0);
            String imageUrl = firstImage.getImage();

            // Tiến hành tải và hiển thị ảnh từ URL bằng Glide
            Glide.with(context)
                    .load(imageUrl)
                    .error(R.drawable.image)
                    .placeholder(R.drawable.image)
                    .centerCrop()
                    .into(viewHolder.img_AnhSp);
        }

        viewHolder.ll_chitietsp.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                Intent intent = new Intent(context, Chitietsanpham.class);
                intent.putExtra("id_product", sanPham.getId());
                intent.putExtra("name", sanPham.getNameproduct());
                intent.putExtra("price", sanPham.getPrice());
                intent.putExtra("about", sanPham.getDescription());
                intent.putExtra("slkho", sanPham.getAmount());
                intent.putExtra("time_product",sanPham.getTime_product());
                intent.putExtra("sold", sanPham.getSold());
                // Chuyển danh sách thành JSON
                String listImageJson = new Gson().toJson(sanPham.getListImage());
                // Đặt chuỗi JSON vào Intent
                intent.putExtra("listImage", listImageJson);

                String listsizeJson = new Gson().toJson(sanPham.getListProp());
                intent.putExtra("listsize", listsizeJson);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mlist != null ? mlist.size() : 0;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tv_nameSanPham,tv_gia,tv_soluong;
        ImageView img_AnhSp;
        FrameLayout ll_chitietsp;


        public ItemViewHolder(View view) {
            super(view);

            tv_nameSanPham = view.findViewById(R.id.tv_nameSp);
            img_AnhSp = view.findViewById(R.id.anh_sp);
            ll_chitietsp = view.findViewById(R.id.id_chitietsp);
            tv_gia = view.findViewById(R.id.tv_gia);
            tv_soluong = view.findViewById(R.id.tv_soluong);

        }

    }
}
