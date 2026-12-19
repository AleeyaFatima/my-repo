package com.example.studentcard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * SQLiteOpenHelper managing persistent local storage of university courses
 * with INSERT, SELECT, UPDATE, and DELETE operations.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "szabist_portal.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_COURSES = "courses";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "course_name";
    private static final String COL_CODE = "course_code";
    private static final String COL_INSTRUCTOR = "instructor_name";
    private static final String COL_CREDITS = "credit_hours";
    private static final String COL_DESCRIPTION = "course_description";

    private static final String TABLE_ANNOUNCEMENTS = "announcements";
    private static final String COL_ANN_ID = "id";
    private static final String COL_ANN_TITLE = "title";
    private static final String COL_ANN_BODY = "body";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_COURSES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_CODE + " TEXT NOT NULL, "
                + COL_INSTRUCTOR + " TEXT NOT NULL, "
                + COL_CREDITS + " INTEGER NOT NULL, "
                + COL_DESCRIPTION + " TEXT)";
        db.execSQL(createTable);
        createAnnouncementsTable(db);
        seedDefaultCourses(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createAnnouncementsTable(db);
        }
    }

    private void createAnnouncementsTable(SQLiteDatabase db) {
        String createAnnouncements = "CREATE TABLE IF NOT EXISTS " + TABLE_ANNOUNCEMENTS + " ("
                + COL_ANN_ID + " INTEGER PRIMARY KEY, "
                + COL_ANN_TITLE + " TEXT NOT NULL, "
                + COL_ANN_BODY + " TEXT NOT NULL)";
        db.execSQL(createAnnouncements);
    }

    private void seedDefaultCourses(SQLiteDatabase db) {
        for (Course course : CourseData.createSampleCourses()) {
            ContentValues values = toContentValues(course);
            db.insert(TABLE_COURSES, null, values);
        }
    }

    private ContentValues toContentValues(Course course) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, course.getCourseName());
        values.put(COL_CODE, course.getCourseCode());
        values.put(COL_INSTRUCTOR, course.getInstructorName());
        values.put(COL_CREDITS, course.getCreditHours());
        values.put(COL_DESCRIPTION, course.getCourseDescription());
        return values;
    }

    /**
     * INSERT: Adds a new course to SQLite and updates its generated row ID.
     */
    public long insertCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        long rowId = db.insert(TABLE_COURSES, null, toContentValues(course));
        course.setId(rowId);
        return rowId;
    }

    /**
     * SELECT: Retrieves all courses stored in SQLite ordered by insertion ID.
     */
    public ArrayList<Course> getAllCourses() {
        ArrayList<Course> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COURSES + " ORDER BY " + COL_ID + " ASC", null)) {
            if (cursor.moveToFirst()) {
                int idIdx = cursor.getColumnIndexOrThrow(COL_ID);
                int nameIdx = cursor.getColumnIndexOrThrow(COL_NAME);
                int codeIdx = cursor.getColumnIndexOrThrow(COL_CODE);
                int instIdx = cursor.getColumnIndexOrThrow(COL_INSTRUCTOR);
                int credIdx = cursor.getColumnIndexOrThrow(COL_CREDITS);
                int descIdx = cursor.getColumnIndexOrThrow(COL_DESCRIPTION);
                do {
                    list.add(new Course(
                            cursor.getLong(idIdx),
                            cursor.getString(nameIdx),
                            cursor.getString(codeIdx),
                            cursor.getString(instIdx),
                            cursor.getInt(credIdx),
                            cursor.getString(descIdx)
                    ));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    /**
     * UPDATE: Updates an existing course row in SQLite matching its ID.
     */
    public int updateCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(
                TABLE_COURSES,
                toContentValues(course),
                COL_ID + " = ?",
                new String[]{String.valueOf(course.getId())}
        );
    }

    /**
     * DELETE: Deletes a course row from SQLite by ID.
     */
    public int deleteCourse(long courseId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_COURSES,
                COL_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
    }

    /**
     * Clears the courses table and re-seeds the default Fall 2026 BSAI 5 courses.
     */
    public void restoreDefaultCourses() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_COURSES, null, null);
            seedDefaultCourses(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Returns the sum of credit hours across all courses in SQLite.
     */
    public int getTotalCreditHours() {
        int total = 0;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT SUM(" + COL_CREDITS + ") FROM " + TABLE_COURSES, null)) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        }
        return total;
    }

    /**
     * Replaces locally cached announcements with the latest synced list from the REST API.
     */
    public void saveAnnouncements(ArrayList<Announcement> announcements) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_ANNOUNCEMENTS, null, null);
            for (Announcement item : announcements) {
                ContentValues values = new ContentValues();
                values.put(COL_ANN_ID, item.getId());
                values.put(COL_ANN_TITLE, item.getTitle());
                values.put(COL_ANN_BODY, item.getBody());
                db.insert(TABLE_ANNOUNCEMENTS, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * SELECT: Reads cached announcements from SQLite for offline viewing.
     */
    public ArrayList<Announcement> getCachedAnnouncements() {
        ArrayList<Announcement> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ANNOUNCEMENTS + " ORDER BY " + COL_ANN_ID + " ASC", null)) {
            if (cursor.moveToFirst()) {
                int idIdx = cursor.getColumnIndexOrThrow(COL_ANN_ID);
                int titleIdx = cursor.getColumnIndexOrThrow(COL_ANN_TITLE);
                int bodyIdx = cursor.getColumnIndexOrThrow(COL_ANN_BODY);
                do {
                    list.add(new Announcement(
                            cursor.getInt(idIdx),
                            cursor.getString(titleIdx),
                            cursor.getString(bodyIdx)
                    ));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }
}
