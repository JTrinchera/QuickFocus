package com.example.flores_mp5

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHandler(context: Context):  SQLiteOpenHelper(context,DATABASE_NAME, null,DATABASE_VERSION) {
    companion object {
        private const val DATABASE_VERSION = 2

        private val DATABASE_NAME = "UsersDatabase"
        private val TABLE_USER = "UserTable"

        //constants or columns
        private val KEY_EMAIL = "email"
        private val KEY_FNAME = "firstname"
        private val KEY_LNAME = "lastname"
        private val KEY_UNAME = "username"
        private val KEY_PASS = "password"

        private val TABLE_TASK = "TaskTable"
        private val KEY_TASK_ID = "task_id"
        private val KEY_TASK_TITLE = "title"
        private val KEY_TASK_DESCRIPTION = "description"
        private val KEY_TASK_TIME = "time"
        private val KEY_USER_EMAIL = "user_email" // Foreign key reference

        private val TABLE_DONE_TASK = "DoneTaskTable"
        private val KEY_DONE_TASK_ID = "done_task_id"
        private val KEY_DONE_TASK_TITLE = "done_title"
        private val KEY_DONE_TASK_DESCRIPTION = "done_description"
        private val KEY_DONE_TASK_TIME = "done_time"
        private val KEY_DONE_USER_EMAIL = "done_user_email" // Foreign key reference
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val CREATE_USERS_TABLE = ("CREATE TABLE " + TABLE_USER + "("
                + KEY_EMAIL + " TEXT PRIMARY KEY, "
                + KEY_FNAME + " TEXT,"
                + KEY_LNAME + " TEXT,"
                + KEY_UNAME + " TEXT,"
                + KEY_PASS + " TEXT)")

        val CREATE_TASKS_TABLE = ("CREATE TABLE " + TABLE_TASK + "("
                + KEY_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_TASK_TITLE + " TEXT,"
                + KEY_TASK_DESCRIPTION + " TEXT,"
                + KEY_TASK_TIME + " TEXT,"
                + KEY_USER_EMAIL + " TEXT,"
                + "FOREIGN KEY(" + KEY_USER_EMAIL + ") REFERENCES " + TABLE_USER + "(" + KEY_EMAIL + "))")

        val CREATE_DONE_TASKS_TABLE = ("CREATE TABLE " + TABLE_DONE_TASK + "("
                + KEY_DONE_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KEY_DONE_TASK_TITLE + " TEXT,"
                + KEY_DONE_TASK_DESCRIPTION + " TEXT,"
                + KEY_DONE_TASK_TIME + " TEXT,"
                + KEY_DONE_USER_EMAIL + " TEXT,"
                + "FOREIGN KEY(" + KEY_DONE_USER_EMAIL + ") REFERENCES " + TABLE_USER + "(" + KEY_EMAIL + "))")


        db?.execSQL(CREATE_USERS_TABLE)
        db?.execSQL(CREATE_TASKS_TABLE)
        db?.execSQL(CREATE_DONE_TASKS_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db!!.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASK")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DONE_TASK")
        onCreate(db)
    }

    fun addUser(user: UserModelClass): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_EMAIL, user.EmailAddress)
        contentValues.put(KEY_FNAME, user.FirstName)
        contentValues.put(KEY_LNAME, user.LastName)
        contentValues.put(KEY_UNAME, user.Username)
        contentValues.put(KEY_PASS, user.Password)

        val success = db.insert(TABLE_USER, null, contentValues)
        db.close()
        return success
    }

    fun loginUser(username: String, password: String): Boolean {
        val db = this.readableDatabase
        val selection = "$KEY_UNAME = ? AND $KEY_PASS = ?"
        val selectionArgs = arrayOf(username, password)
        val cursor = db.query(TABLE_USER, null, selection, selectionArgs, null, null, null)

        val userExists = cursor.moveToFirst() && cursor.count > 0
        cursor.close()

        return userExists
    }

    fun getUserInfo(username: String): UserModelClass? {
        val db = this.readableDatabase
        val selection = "$KEY_UNAME = ?"
        val selectionArgs = arrayOf(username)
        val cursor: Cursor = db.query(TABLE_USER, null, selection, selectionArgs, null, null, null)

        return cursor.use {
            if (it.moveToFirst()) {
                val emailIndex = it.getColumnIndex(KEY_EMAIL)
                val firstNameIndex = it.getColumnIndex(KEY_FNAME)
                val lastNameIndex = it.getColumnIndex(KEY_LNAME)
                val usernameIndex = it.getColumnIndex(KEY_UNAME)
                val passwordIndex = it.getColumnIndex(KEY_PASS)

                if (emailIndex != -1 && firstNameIndex != -1 && lastNameIndex != -1 &&
                    usernameIndex != -1 && passwordIndex != -1
                ) {
                    UserModelClass(
                        it.getString(emailIndex),
                        it.getString(firstNameIndex),
                        it.getString(lastNameIndex),
                        it.getString(usernameIndex),
                        it.getString(passwordIndex)
                    )
                } else {
                    null
                }
            } else {
                null
            }
        }
    }

    @SuppressLint("Range")
    fun getTaskIdForUser(task: TaskViewModel, userEmail: String): Int {
        val db = this.readableDatabase
        val selection = "$KEY_TASK_TITLE = ? AND $KEY_TASK_DESCRIPTION = ? AND $KEY_TASK_TIME = ? AND $KEY_USER_EMAIL = ?"
        val selectionArgs = arrayOf(task.title, task.description, task.time, userEmail)
        val cursor: Cursor = db.query(TABLE_TASK, arrayOf(KEY_TASK_ID), selection, selectionArgs, null, null, null)

        return cursor.use {
            if (it.moveToFirst()) {
                it.getInt(it.getColumnIndex(KEY_TASK_ID))
            } else {
                -1 // Return -1 if the task is not found
            }
        }
    }




    fun addTaskForUser(task: TaskViewModel, userEmail: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_TASK_TITLE, task.title)
        contentValues.put(KEY_TASK_DESCRIPTION, task.description)
        contentValues.put(KEY_TASK_TIME, task.time)
        contentValues.put(KEY_USER_EMAIL, userEmail) // Set the foreign key

        val success = db.insert(TABLE_TASK, null, contentValues)
        db.close()
        return success
    }


    @SuppressLint("Range")
    fun getTasksForUser(userEmail: String): ArrayList<TaskViewModel> {
        val tasksList = ArrayList<TaskViewModel>()
        val db = this.readableDatabase
        val selection = "$KEY_USER_EMAIL = ?"
        val selectionArgs = arrayOf(userEmail)
        val cursor: Cursor = db.query(TABLE_TASK, null, selection, selectionArgs, null, null, null)

        if (cursor.moveToFirst()) {
            do {
                val taskId = cursor.getInt(cursor.getColumnIndex(KEY_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndex(KEY_TASK_TITLE))
                val description = cursor.getString(cursor.getColumnIndex(KEY_TASK_DESCRIPTION))
                val time = cursor.getString(cursor.getColumnIndex(KEY_TASK_TIME))

                val task = TaskViewModel(title, description, time)
                tasksList.add(task)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return tasksList
    }

    fun deleteTaskForUser(taskId: Int): Boolean {
        val db = this.writableDatabase
        val whereClause = "$KEY_TASK_ID = ?"
        val whereArgs = arrayOf(taskId.toString())

        val deletedRows = db.delete(TABLE_TASK, whereClause, whereArgs)
        db.close()

        return deletedRows > 0
    }


    fun addDoneTaskForUser(task: TaskViewModel, userEmail: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_DONE_TASK_TITLE, task.title)
        contentValues.put(KEY_DONE_TASK_DESCRIPTION, task.description)
        contentValues.put(KEY_DONE_TASK_TIME, task.time)
        contentValues.put(KEY_DONE_USER_EMAIL, userEmail) // Set the foreign key

        val success = db.insert(TABLE_DONE_TASK, null, contentValues)
        db.close()
        return success
    }

    @SuppressLint("Range")
    fun getDoneTasksForUser(userEmail: String): ArrayList<TaskViewModel> {
        val doneTasksList = ArrayList<TaskViewModel>()
        val db = this.readableDatabase
        val selection = "$KEY_DONE_USER_EMAIL = ?"
        val selectionArgs = arrayOf(userEmail)
        val cursor: Cursor = db.query(TABLE_DONE_TASK, null, selection, selectionArgs, null, null, null)

        if (cursor.moveToFirst()) {
            do {
                val taskId = cursor.getInt(cursor.getColumnIndex(KEY_DONE_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndex(KEY_DONE_TASK_TITLE))
                val description = cursor.getString(cursor.getColumnIndex(KEY_DONE_TASK_DESCRIPTION))
                val time = cursor.getString(cursor.getColumnIndex(KEY_DONE_TASK_TIME))

                val task = TaskViewModel(title, description, time)
                doneTasksList.add(task)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return doneTasksList
    }

}
