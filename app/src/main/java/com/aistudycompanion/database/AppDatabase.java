package com.aistudycompanion.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.aistudycompanion.database.dao.CourseDao;
import com.aistudycompanion.database.entities.CourseEntity;

@Database(entities = {CourseEntity.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract CourseDao courseDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "ai_study_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
