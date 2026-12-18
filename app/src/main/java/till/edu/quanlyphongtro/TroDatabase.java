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

    public boolean hasRooms() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM rooms", null);
        boolean result = cursor.moveToFirst() && cursor.getInt(0) > 0;
        cursor.close();
        return result;
    }

    public void seedReportSample() {
        if (hasRooms()) return;
        addRoom("Phòng 101", 2500000, "");
        addRoom("Phòng 102", 2300000, "");
        addRoom("Phòng 201", 2800000, "");
        addRoom("Phòng 202", 2800000, "");
        addRoom("Phòng 301", 3000000, "");
        Cursor room = getReadableDatabase().rawQuery("SELECT _id FROM rooms WHERE name=?", new String[]{"Phòng 101"});
        if (room.moveToFirst()) {
            java.util.Calendar today = java.util.Calendar.getInstance();
            addInvoice(room.getLong(0), today.get(java.util.Calendar.MONTH) + 1,
                    today.get(java.util.Calendar.YEAR), 85, 7, 2972500);
        }
        room.close();
    }

    public void completeReportImageSample() {
        SQLiteDatabase db = getWritableDatabase();
        Cursor count = db.rawQuery("SELECT COUNT(*) FROM rooms", null);
        int existing = count.moveToFirst() ? count.getInt(0) : 0;
        count.close();
        if (existing != 5) return;

        addRoom("Phòng 302", 3000000, "Dữ liệu mẫu");
        addRoom("Phòng 303", 2800000, "Dữ liệu mẫu");
        addRoom("Phòng 304", 2600000, "Dữ liệu mẫu");
        addRoom("Phòng 305", 2500000, "Dữ liệu mẫu");
        addRoom("Phòng 401", 3200000, "Dữ liệu mẫu");
        addRoom("Phòng 402", 3000000, "Dữ liệu mẫu");
        addRoom("Phòng 403", 2800000, "Dữ liệu mẫu");

        db.execSQL("UPDATE rooms SET occupied=1 WHERE name IN ('Phòng 101','Phòng 201','Phòng 202','Phòng 302','Phòng 303','Phòng 304','Phòng 305','Phòng 401','Phòng 402')");
        java.util.Calendar today = java.util.Calendar.getInstance();
        int month = today.get(java.util.Calendar.MONTH) + 1;
        int year = today.get(java.util.Calendar.YEAR);
        String[] sampleRooms = {"Phòng 102", "Phòng 201", "Phòng 202", "Phòng 301"};
        for (String roomName : sampleRooms) {
            Cursor room = db.rawQuery("SELECT _id FROM rooms WHERE name=?", new String[]{roomName});
            if (room.moveToFirst()) {
                boolean paid = roomName.equals("Phòng 301");
                ContentValues invoice = new ContentValues();
                invoice.put("room_id", room.getLong(0));
                invoice.put("month", month);
                invoice.put("year", year);
                invoice.put("electricity", 85);
                invoice.put("water", 7);
                invoice.put("total", paid ? 25000000 : 2972500);
                invoice.put("paid", paid ? 1 : 0);
                db.insert("invoices", null, invoice);
            }
            room.close();
        }
    }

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

    public Cursor tenants() {
        return getReadableDatabase().rawQuery(
                "SELECT tenants.name, tenants.phone, rooms.name, tenants.move_in, tenants.contract_end, tenants.deposit "
                        + "FROM tenants INNER JOIN rooms ON tenants.room_id=rooms._id ORDER BY tenants.name", null);
    }

    public long addTenant(String name, String phone, long roomId, String moveIn, String contractEnd, long deposit) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("room_id", roomId);
        values.put("move_in", moveIn);
        values.put("contract_end", contractEnd);
        values.put("deposit", deposit);
        long id = db.insert("tenants", null, values);
        if (id != -1) {
            ContentValues room = new ContentValues();
            room.put("occupied", 1);
            db.update("rooms", room, "_id=?", new String[]{String.valueOf(roomId)});
        }
        return id;
    }

    public Cursor availableRooms() {
        return getReadableDatabase().rawQuery(
                "SELECT _id, name FROM rooms WHERE occupied=0 ORDER BY name", null);
    }

    public Cursor summary(int month, int year) {
        return getReadableDatabase().rawQuery(
                "SELECT (SELECT COUNT(*) FROM rooms), "
                        + "(SELECT COUNT(*) FROM rooms WHERE occupied=0), "
                        + "(SELECT COALESCE(SUM(total),0) FROM invoices WHERE paid=1 AND month=? AND year=?), "
                        + "(SELECT COALESCE(SUM(total),0) FROM invoices WHERE paid=0)",
                new String[]{String.valueOf(month), String.valueOf(year)});
    }

    public Cursor invoiceRooms() {
        return getReadableDatabase().rawQuery("SELECT _id,name,rent FROM rooms ORDER BY name", null);
    }

    public Cursor invoices() {
        return getReadableDatabase().rawQuery(
                "SELECT invoices._id, rooms.name, invoices.month, invoices.year, invoices.electricity, "
                        + "invoices.water, invoices.total, invoices.paid FROM invoices "
                        + "INNER JOIN rooms ON invoices.room_id=rooms._id ORDER BY invoices.year DESC, invoices.month DESC", null);
    }

    public long addInvoice(long roomId, int month, int year, long electricity, long water, long total) {
        ContentValues values = new ContentValues();
        values.put("room_id", roomId);
        values.put("month", month);
        values.put("year", year);
        values.put("electricity", electricity);
        values.put("water", water);
        values.put("total", total);
        return getWritableDatabase().insert("invoices", null, values);
    }

    public boolean markInvoicePaid(long invoiceId) {
        ContentValues values = new ContentValues();
        values.put("paid", 1);
        return getWritableDatabase().update("invoices", values, "_id=?", new String[]{String.valueOf(invoiceId)}) > 0;
    }

    public boolean deleteRoom(long id) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor linked = db.rawQuery("SELECT (SELECT COUNT(*) FROM tenants WHERE room_id=?) + (SELECT COUNT(*) FROM invoices WHERE room_id=?)", new String[]{String.valueOf(id), String.valueOf(id)});
        boolean hasHistory = linked.moveToFirst() && linked.getInt(0) > 0;
        linked.close();
        return !hasHistory && db.delete("rooms", "_id=?", new String[]{String.valueOf(id)}) > 0;
    }
}
