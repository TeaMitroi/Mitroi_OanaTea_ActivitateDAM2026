package com.example.laborator4_taskindividual;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Metrou.class}, version=1)
public abstract class MetrouDatabase extends RoomDatabase {
    public abstract MetrouDAO getMetrouDAO();
    private static MetrouDatabase instanta = null;

    public static synchronized MetrouDatabase getInstance(Context context) {
        if (instanta == null) {
            instanta = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MetrouDatabase.class,
                            "MetrouDatabase")
                    .allowMainThreadQueries()
                    .build();
        }
        return instanta;
    }
}
