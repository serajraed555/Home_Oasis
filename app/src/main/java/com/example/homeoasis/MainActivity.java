package com.example.homeoasis;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.homeoasis.databinding.ActivityMainBinding;

import me.relex.circleindicator.CircleIndicator3;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.next.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HomeDashboard.class);
            startActivity(intent);
        });

        ViewPager2 viewPager2 = findViewById(R.id.view_pager2);
        CircleIndicator3 indicator = findViewById(R.id.indicator);

        // Link ViewPager2 with CircleIndicator3
        indicator.setViewPager(viewPager2);
    }
}