package com.example.lab.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NoteDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";

    public NoteDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "body TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No migration for this lab.
    }

    /** @return the new row id, or -1 on failure. */
    public long insert(String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    /** Newest first. */
    public List<Note> queryAll() {
        List<Note> notes = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(
                TABLE,
                new String[]{"_id", "body"},
                null, null, null, null,
                "_id DESC");
        try {
            int idColumn = cursor.getColumnIndexOrThrow("_id");
            int bodyColumn = cursor.getColumnIndexOrThrow("body");
            while (cursor.moveToNext()) {
                notes.add(new Note(cursor.getLong(idColumn), cursor.getString(bodyColumn)));
            }
        } finally {
            cursor.close();
        }
        return notes;
    }

    /** @return the number of rows updated (0 if the id is absent). */
    public int update(long id, String body) {
        ContentValues values = new ContentValues();
        values.put("body", body);
        return getWritableDatabase().update(
                TABLE, values, "_id = ?", new String[]{String.valueOf(id)});
    }

    /** @return the number of rows deleted (0 if the id is absent). */
    public int delete(long id) {
        return getWritableDatabase().delete(
                TABLE, "_id = ?", new String[]{String.valueOf(id)});
    }

    public int count() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }
}
