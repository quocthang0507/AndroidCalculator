package vn.edu.itdlu.a1610207.calculator.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class Database extends SQLiteOpenHelper {
    private static final String TAG = "1610207_Calculator";
    private static final int DB_VERSION = 1;
    private static final String DB_NAME = "Calculations";
    private static final String TABLE_NAME = "Calculation";
    private static final String COL_ID = "ID";
    private static final String COL_EXP = "Expression";
    private static final String COL_RESULT = "Result";

    public Database(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.i(TAG, "Database is being created...");
        String creationScript = "CREATE TABLE " + TABLE_NAME + " ( " +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EXP + " TEXT, " +
                COL_RESULT + " TEXT ); ";
        db.execSQL(creationScript);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.i(TAG, "Database is being upgraded...");
        String upgradeScript = "DROP TABLE IF EXISTS " + TABLE_NAME;
        db.execSQL(upgradeScript);
        onCreate(db);
    }

    public void deleteAll() {
        Log.i(TAG, "Deleting all calculation history...");
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, null, null);
        }
    }

    public void delete(Calculation calc) {
        Log.i(TAG, "Deleting calculation id=" + calc.getId());
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(calc.getId())});
        }
    }

    public void deleteOthers(Calculation calc) {
        Log.i(TAG, "Deleting calculations other than id=" + calc.getId());
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_NAME, COL_ID + " != ?", new String[]{String.valueOf(calc.getId())});
        }
    }

    public long add(Calculation calc) {
        Log.i(TAG, "Adding calculation to database...");
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(COL_EXP, calc.getExpression());
            values.put(COL_RESULT, calc.getResult());
            long insertedId = db.insert(TABLE_NAME, null, values);
            if (insertedId != -1) {
                calc.setId((int) insertedId);
            }
            return insertedId;
        }
    }

    public void update(Calculation calc) {
        Log.i(TAG, "Updating calculation id=" + calc.getId());
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(COL_EXP, calc.getExpression());
            values.put(COL_RESULT, calc.getResult());
            db.update(TABLE_NAME, values, COL_ID + " = ?", new String[]{String.valueOf(calc.getId())});
        }
    }

    public List<Calculation> getAll() {
        Log.i(TAG, "Reading all calculations...");
        List<Calculation> result = new ArrayList<>();
        String selectQuery = "SELECT " + COL_ID + ", " + COL_EXP + ", " + COL_RESULT
                + " FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(selectQuery, null)) {
            if (cursor.moveToFirst()) {
                do {
                    Calculation calc = new Calculation();
                    calc.setId(cursor.getInt(0));
                    calc.setExpression(cursor.getString(1));
                    calc.setResult(cursor.getString(2));
                    result.add(calc);
                } while (cursor.moveToNext());
            }
        }
        return result;
    }

    public int getCount() {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_NAME;
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(countQuery, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        }
    }
}
