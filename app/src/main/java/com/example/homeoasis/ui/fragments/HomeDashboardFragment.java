package com.example.homeoasis.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.homeoasis.R;
import com.example.homeoasis.data.AppDatabase;
import com.example.homeoasis.databinding.ActivityMainBinding;
import com.example.homeoasis.model.MyPlant;
import com.example.homeoasis.ui.activities.AuthActivity;
import com.example.homeoasis.ui.activities.HomeDashboard;
import com.example.homeoasis.ui.adapters.MyGardenAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.List;

public class HomeDashboardFragment extends Fragment {
    private ActivityMainBinding binding;
    private boolean isLoading = false;

    public HomeDashboardFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = ActivityMainBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.recyclerMyGarden.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));

        displayDailyTip();
        updateGreeting();

        binding.ivLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            if (getContext() != null) {
                getContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE).edit().putBoolean("is_guest", false).apply();
            }
            Intent intent = new Intent(getActivity(), AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) getActivity().finish();
        });

        binding.next.setOnClickListener(v -> {
            if (getActivity() instanceof HomeDashboard) {
                ((HomeDashboard) getActivity()).navigateToPlantDoctor();
            }
        });
    }

    private void loadMyGardenData() {
        if (isLoading) return;
        isLoading = true;
        
        new Thread(() -> {
            try {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                String userId = (user != null) ? user.getUid() : "GUEST_USER";

                AppDatabase db = AppDatabase.getInstance(getContext());
                List<MyPlant> myPlants = db.plantDao().getAllMyPlants(userId);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (myPlants != null) {
                            if (!myPlants.isEmpty()) {
                                MyGardenAdapter adapter = new MyGardenAdapter(myPlants);
                                binding.recyclerMyGarden.setAdapter(adapter);
                            } else {
                                // تنظيف القائمة إذا كان المستخدم جديداً وليس لديه نباتات
                                binding.recyclerMyGarden.setAdapter(null);
                            }
                            binding.tvGardenSummary.setText(getString(R.string.garden_summary_format, myPlants.size()));
                        }
                        isLoading = false;
                    });
                }
            } catch (Exception e) {
                isLoading = false;
            }
        }).start();
    }

    private void displayDailyTip() {
        String[] tips = {
            getString(R.string.tip_1),
            getString(R.string.tip_2),
            getString(R.string.tip_3),
            getString(R.string.tip_4),
            getString(R.string.tip_5),
            getString(R.string.tip_6),
            getString(R.string.tip_7),
            getString(R.string.tip_8),
            getString(R.string.tip_9),
            getString(R.string.tip_10)
        };
        int dayOfYear = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR);
        String todayTip = tips[dayOfYear % tips.length];
        binding.tvDailyTip.setText(todayTip);
    }

    private void updateGreeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour >= 5 && hour < 12) greeting = getString(R.string.greeting_morning);
        else if (hour >= 12 && hour < 18) greeting = getString(R.string.greeting_afternoon);
        else greeting = getString(R.string.greeting_evening);
        
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String displayName = user.getDisplayName();
            if (displayName != null && !displayName.isEmpty()) {
                greeting = greeting + " يا " + displayName;
            } else if (user.getEmail() != null) {
                greeting = greeting + "\n" + user.getEmail();
            } else if (user.isAnonymous()) {
                greeting = greeting + "\n" + getString(R.string.guest_btn);
            }
        }

        if (isAdded()) {
            binding.tvGreeting.setText(greeting);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMyGardenData();
        displayDailyTip();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
