package com.example.mvvmcode4.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val dob: String,
    val gender: String,
    val contactNumber: String,
    val email: String,
    val parentInfo: String,
    val address: String,
    val classGrade: String,
    val department: String,
    val admissionDate: String,
    val attendancePercentage: Double,
    val academicPerformance: String,
)
