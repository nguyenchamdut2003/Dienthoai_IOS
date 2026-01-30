package com.example.dienthoai_ios.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dienthoai_ios.API;
import com.example.dienthoai_ios.Activity.CartOrderActivity;
import com.example.dienthoai_ios.Adapter.Adapter_SanPham;
import com.example.dienthoai_ios.DTO.DTO_SanPham;
import com.example.dienthoai_ios.Interface_retrofit.SanPhamInterface;
import com.example.dienthoai_ios.R;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Fragment_trangchu extends Fragment {
    static String url = API.URL;
    RecyclerView rcv_3, rcv_trending;
    Adapter_SanPham arrayAdapter;
    static final String BASE_URL = url +"/productapi/";
    ArrayList<DTO_SanPham> mlist, listTrending, mlistAll ;
    Adapter_SanPham adapterTrending;
    ImageView imggiohang;
    SearchView sv_pro;
    public Fragment_trangchu() {

    }

    public static Fragment_trangchu newInstance(){
        Fragment_trangchu fragmentTrangchu = new Fragment_trangchu();
        return fragmentTrangchu;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View viewok = inflater.inflate(R.layout.fragment_trangchu, container, false);
        rcv_3 = viewok.findViewById(R.id.rcv3);
        rcv_trending = viewok.findViewById(R.id.rcv_trending);
        sv_pro = viewok.findViewById(R.id.sv_pro);
        mlistAll = new ArrayList<>();

        //danh sách sản phẩm
        mlist = new ArrayList<DTO_SanPham>();
        arrayAdapter = new Adapter_SanPham(getContext());
        rcv_3.setAdapter(arrayAdapter);
        GetListSanPham();
        setupSearch();

        listTrending = new ArrayList<>();
        adapterTrending = new Adapter_SanPham(getContext());
        rcv_trending.setAdapter(adapterTrending);

        LinearLayoutManager lm = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        rcv_trending.setLayoutManager(lm);
        GetTrending(10);
        imggiohang = viewok.findViewById(R.id.ic_giohang);
        imggiohang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), CartOrderActivity.class );
                startActivity(intent);
            }
        });
        return viewok;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }
    // ====== Retrofit builder (tách ra dùng chung) ======
    private SanPhamInterface createApi() {
        Gson gson = new GsonBuilder().setLenient().create();

        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .readTimeout(20, TimeUnit.SECONDS)
                .connectTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(interceptor)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();

        return retrofit.create(SanPhamInterface.class);
    }
    void GetTrending(int limit) {
        SanPhamInterface api = createApi();

        api.lay_ban_chay(limit).enqueue(new Callback<List<DTO_SanPham>>() {
            @Override
            public void onResponse(Call<List<DTO_SanPham>> call, Response<List<DTO_SanPham>> response) {
                if (!response.isSuccessful()) return;

                listTrending.clear();
                List<DTO_SanPham> data = response.body();
                if (data != null) {
                    // data backend đã lọc status/amount rồi -> chỉ add thôi
                    listTrending.addAll(data);
                }
                adapterTrending.setList(listTrending);
                adapterTrending.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<DTO_SanPham>> call, Throwable t) {
                Log.e("TRENDING", "onFailure: " + t.getLocalizedMessage());
            }
        });
    }
    void GetListSanPham() {
        SanPhamInterface api = createApi();

        api.lay_danh_sach().enqueue(new Callback<List<DTO_SanPham>>() {
            @Override
            public void onResponse(Call<List<DTO_SanPham>> call, Response<List<DTO_SanPham>> response) {
                if (!response.isSuccessful()) return;

                mlist.clear();
                mlistAll.clear();

                List<DTO_SanPham> dtoSanPhams = response.body();
                if (dtoSanPhams != null) {
                    for (DTO_SanPham p : dtoSanPhams) {
                        if (p.isStatus() && p.getAmount() > 0) {
                            mlistAll.add(p); // lưu FULL để search
                        }
                    }
                }

// hiển thị ban đầu = full list
                arrayAdapter.setList(mlistAll);
                arrayAdapter.notifyDataSetChanged();

            }

            @Override
            public void onFailure(Call<List<DTO_SanPham>> call, Throwable t) {
                Log.e("ALL", "onFailure: " + t.getLocalizedMessage());
            }
        });
    }
    private void setupSearch() {
        // để SearchView không auto-focus làm nhảy layout
        sv_pro.clearFocus();

        sv_pro.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProducts(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return true;
            }
        });
    }
    private void filterProducts(String key) {
        if (key == null) key = "";
        String q = key.trim().toLowerCase();

        ArrayList<DTO_SanPham> filtered = new ArrayList<>();
        if (q.isEmpty()) {
            filtered.addAll(mlistAll);
        } else {
            for (DTO_SanPham p : mlistAll) {
                String name = p.getNameproduct(); // đúng getter của bạn
                if (name != null && name.toLowerCase().contains(q)) {
                    filtered.add(p);
                }
            }
        }

        arrayAdapter.setList(filtered);
        arrayAdapter.notifyDataSetChanged();
    }
}
