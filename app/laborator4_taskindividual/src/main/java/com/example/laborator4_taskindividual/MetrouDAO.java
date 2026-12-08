package com.example.laborator4_taskindividual;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MetrouDAO {
    @Insert
    void insertMetrou(Metrou metrou);

    @Query("SELECT * FROM METROU")
    List<Metrou> getAllMetrouri();

    @Query("SELECT * FROM METROU WHERE id = :id")
    Metrou getMetrouById(int id);

    @Update
    void update(Metrou metrou);

    @Delete
    void delete(Metrou metrou);
}
