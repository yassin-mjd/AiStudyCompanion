package com.aistudycompanion.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.aistudycompanion.models.Course;
import com.aistudycompanion.repository.CourseRepository;
import java.util.List;

public class CourseViewModel extends AndroidViewModel {
    private CourseRepository courseRepository;

    public CourseViewModel(@NonNull Application application) {
        super(application);
        courseRepository = new CourseRepository(application);
    }

    public LiveData<List<Course>> getCourses() {
        return courseRepository.getCourses();
    }
}
