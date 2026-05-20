package com.aistudycompanion.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.aistudycompanion.adapters.CourseAdapter;
import com.aistudycompanion.databinding.FragmentLibraryBinding;
import com.aistudycompanion.viewmodels.CourseViewModel;

public class LibraryFragment extends Fragment {
    private FragmentLibraryBinding binding;
    private CourseViewModel courseViewModel;
    private CourseAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new CourseAdapter();
        binding.rvLibrary.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvLibrary.setAdapter(adapter);

        courseViewModel = new ViewModelProvider(this).get(CourseViewModel.class);
        courseViewModel.getCourses().observe(getViewLifecycleOwner(), courses -> {
            if (courses != null) {
                adapter.setCourses(courses);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
