package com.example.homeoasis.ui.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.homeoasis.R;
import com.example.homeoasis.ui.adapters.ViewPagerAdapter;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;
import me.relex.circleindicator.CircleIndicator3;

public class Home extends AppCompatActivity {
    private List<String> titlesList = new ArrayList<>();
    private List<String> descList = new ArrayList<>();
    private List<Integer> imagesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        if (prefs.getBoolean("onboarding_finished", false)) {
            if (FirebaseAuth.getInstance().getCurrentUser() != null || prefs.getBoolean("is_guest", false)) {
                startActivity(new Intent(this, HomeDashboard.class));
            } else {
                startActivity(new Intent(this, AuthActivity.class));
            }
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        ViewPager2 viewPager2 = findViewById(R.id.view_pager_onboarding);
        CircleIndicator3 indicator = findViewById(R.id.indicator_onboarding);
        Button nextButton = findViewById(R.id.btn_next_onboarding);

        postToList();
        
        viewPager2.setAdapter(new ViewPagerAdapter(titlesList, descList, imagesList));
        viewPager2.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
        indicator.setViewPager(viewPager2);

        viewPager2.setPageTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            page.setScaleY(0.85f + r * 0.15f);
            page.setAlpha(0.5f + r * 0.5f);
        });

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                nextButton.setText(position == titlesList.size() - 1 ? getString(R.string.start_now) : getString(R.string.next_btn));
            }
        });

        nextButton.setOnClickListener(v -> {
            int current = viewPager2.getCurrentItem();
            if (current < titlesList.size() - 1) {
                viewPager2.setCurrentItem(current + 1, true);
            } else {
                prefs.edit().putBoolean("onboarding_finished", true).apply();
                startActivity(new Intent(Home.this, AuthActivity.class));
                finish();
            }
        });
    }

    private void addToList(String title, String description, int image) {
        titlesList.add(title);
        descList.add(description);
        imagesList.add(image);
    }

    private void postToList() {
        addToList(getString(R.string.a1), getString(R.string.a2), R.drawable.pot2);
        addToList(getString(R.string.a3), getString(R.string.a4), R.drawable.pot3);
        addToList(getString(R.string.a5), getString(R.string.a6), R.drawable.pot1);
    }
}
