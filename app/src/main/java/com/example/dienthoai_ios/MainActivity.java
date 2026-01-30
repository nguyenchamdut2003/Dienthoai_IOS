package com.example.dienthoai_ios;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.dienthoai_ios.Fragments.Fragment_chat;
import com.example.dienthoai_ios.Fragments.Fragment_profile;
import com.example.dienthoai_ios.Fragments.Fragment_trangchu;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {
    private FragmentManager fragmentManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        //code giao diện menu bottom navigation
        fragmentManager = getSupportFragmentManager();
        Fragment_trangchu fragmentTrangchu = new Fragment_trangchu();
        fragmentManager.beginTransaction().add(R.id.fragment_container, fragmentTrangchu).commit();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_trangchu){
                    ralaceFragment(Fragment_trangchu.newInstance());
                } else if (id == R.id.nav_taikhoan) {
                    ralaceFragment(Fragment_profile.newInstance());
                }else if(id == R.id.nav_tinnhan){
                    ralaceFragment(Fragment_chat.newInstance());
                }else{

                }
                return true;
            }
        });
    }
    public void ralaceFragment(Fragment fragment){
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}