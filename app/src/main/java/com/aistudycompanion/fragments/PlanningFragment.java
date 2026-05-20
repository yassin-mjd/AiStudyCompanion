package com.aistudycompanion.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aistudycompanion.adapters.ScheduleAdapter;
import com.aistudycompanion.databinding.FragmentPlanningBinding;
import com.aistudycompanion.models.Schedule;
import java.util.ArrayList;
import java.util.List;

public class PlanningFragment extends Fragment {
    private FragmentPlanningBinding binding;
    private ScheduleAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlanningBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ScheduleAdapter();
        binding.rvSchedule.setAdapter(adapter);

        // Dummy data for schedule
        List<Schedule> dummySchedules = new ArrayList<>();
        dummySchedules.add(new Schedule("Math Study Session", "10:00 AM", "2023-10-27"));
        dummySchedules.add(new Schedule("AI Lecture Recording", "02:00 PM", "2023-10-27"));
        adapter.setSchedules(dummySchedules);

        binding.calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            // In a real app, fetch schedule for specific date from backend
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
