package com.aistudycompanion.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.aistudycompanion.database.entities.CourseEntity;
import java.util.List;

@Dao
public interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCourses(List<CourseEntity> courses);

    @Query("SELECT * FROM courses")
    LiveData<List<CourseEntity>> getAllCourses();

    @Query("DELETE FROM courses")
    void deleteAll();
}
