package till.edu.quanlyphongtro;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class TroDatabase extends SQLiteOpenHelper {
    public TroDatabase(Context context) {
        super(context, "quan_ly_phong_tro.db", null, 1);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE rooms (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, rent INTEGER NOT NULL, note TEXT, occupied INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE tenants (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT, room_id INTEGER NOT NULL, move_in TEXT, contract_end TEXT, deposit INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(room_id) REFERENCES rooms(_id))");
        db.execSQL("CREATE TABLE invoices (_id INTEGER PRIMARY KEY AUTOINCREMENT, room_id INTEGER NOT NULL, month INTEGER NOT NULL, year INTEGER NOT NULL, electricity INTEGER NOT NULL, water INTEGER NOT NULL, total INTEGER NOT NULL, paid INTEGER NOT NULL DEFAULT 0, UNIQUE(room_id, month, year), FOREIGN KEY(room_id) REFERENCES rooms(_id))");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public long addRoom(String name, long rent, String note) {
        ContentValues values = new ContentValues();
        values.put("name", name); values.put("rent", rent); values.put("note", note);
        return getWritableDatabase().insert("rooms", null, values);
    }

    public boolean updateRoom(long id, String name, long rent, String note) {
        ContentValues values = new ContentValues();
        values.put("name", name); values.put("rent", rent); values.put("note", note);
        return getWritableDatabase().update("rooms", values, "_id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public Cursor rooms() {
        return getReadableDatabase().rawQuery("SELECT _id,name,rent,note,occupied FROM rooms ORDER BY name", null);
    }

    public boolean deleteRoom(long id) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor linked = db.rawQuery("SELECT (SELECT COUNT(*) FROM tenants WHERE room_id=?) + (SELECT COUNT(*) FROM invoices WHERE room_id=?)", new String[]{String.valueOf(id), String.valueOf(id)});
        boolean hasHistory = linked.moveToFirst() && linked.getInt(0) > 0;
        linked.close();
        return !hasHistory && db.delete("rooms", "_id=?", new String[]{String.valueOf(id)}) > 0;
    }
}
