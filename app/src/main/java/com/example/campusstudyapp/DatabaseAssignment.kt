package com.example.campusstudyapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

// ==========================================
// Student: Kunwar Bibek (ID: 2025621097)
// Course: Mobile App Application [C] (JEIU)
// ==========================================

// 1. Data Class Example
data class StudentModel(val id: Int, val name: String, val course: String)

// 2. Open Parent Class & Inheritance Example
open class AcademicPerson(val fullName: String) {
    open fun getRoleDetails(): String {
        return "Role: Academic Person - $fullName"
    }
}

class UniversityStudent(fullName: String, val studentId: String) : AcademicPerson(fullName) {
    override fun getRoleDetails(): String {
        return "Student: $fullName (ID: $studentId)"
    }
}

// 3. Singleton Object with Thread-Safe Synchronization
object AppConfigManager {
    var sessionCounter = 0
        private set

    @Synchronized
    fun incrementSession() {
        sessionCounter++
    }
}

// 4. Android SQLite Database Helper (CRUD Implementation)
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "student_records.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "students"
        const val COLUMN_ID = "_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_COURSE = "course"
        const val TAG = "DatabaseHelper"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = ("CREATE TABLE $TABLE_NAME ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_NAME TEXT, "
                + "$COLUMN_COURSE TEXT)")
        db.execSQL(createTableQuery)
        Log.d(TAG, "Table Created: $TABLE_NAME")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // CREATE: Insert Data
    fun insertStudent(name: String, course: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_COURSE, course)
        }
        val id = db.insert(TABLE_NAME, null, values)
        Log.d(TAG, "Inserted Student: $name with ID: $id")
        return id
    }

    // READ: Query All Data
    fun getAllStudents(): List<StudentModel> {
        val studentList = mutableListOf<StudentModel>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NAME, null, null, null, null, null, null)

        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID))
                val name = it.getString(it.getColumnIndexOrThrow(COLUMN_NAME))
                val course = it.getString(it.getColumnIndexOrThrow(COLUMN_COURSE))
                studentList.add(StudentModel(id, name, course))
            }
        }
        Log.d(TAG, "Fetched ${studentList.size} students")
        return studentList
    }

    // UPDATE: Modify Data
    fun updateStudent(id: Int, newName: String, newCourse: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, newName)
            put(COLUMN_COURSE, newCourse)
        }
        val rowsAffected = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        Log.d(TAG, "Updated ID: $id, Rows Affected: $rowsAffected")
        return rowsAffected
    }

    // DELETE: Remove Data
    fun deleteStudent(id: Int): Int {
        val db = this.writableDatabase
        val rowsDeleted = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        Log.d(TAG, "Deleted ID: $id, Rows Deleted: $rowsDeleted")
        return rowsDeleted
    }
}

/**
 * Demo function to showcase the assignment components.
 */
fun performAssignmentDemo(context: Context) {
    Log.d("AssignmentDemo", "--- Starting Database Assignment Demo ---")

    // 1. Inheritance Demo
    val student = UniversityStudent("Kunwar Bibek", "2025621097")
    Log.d("AssignmentDemo", student.getRoleDetails())

    // 2. Singleton Demo
    AppConfigManager.incrementSession()
    Log.d("AssignmentDemo", "Session Counter: ${AppConfigManager.sessionCounter}")

    // 3. SQLite Demo
    val dbHelper = DatabaseHelper(context)
    val id = dbHelper.insertStudent("Kunwar Bibek", "Mobile App Development")
    
    val students = dbHelper.getAllStudents()
    students.forEach { 
        Log.d("AssignmentDemo", "Found Student: ${it.name} in ${it.course}")
    }

    dbHelper.updateStudent(id.toInt(), "Kunwar Bibek", "Advanced Android Development")
    Log.d("AssignmentDemo", "--- Assignment Demo Completed ---")
}
