package com.polarscoop.driver.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.polarscoop.driver.models.Delivery;
import com.polarscoop.driver.models.OrderItem;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper for Polar Scoop Driver V2.
 *
 * Schema
 * ──────
 * TABLE deliveries  : id, store_name, address, status, failed_reason
 * TABLE order_items : id, delivery_id, flavor_name, quantity
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Constants ─────────────────────────────────────────────────────────────
    private static final String DB_NAME    = "polar_scoop_v2.db";
    private static final int    DB_VERSION = 1;

    // deliveries table
    private static final String T_DELIVERY      = "deliveries";
    private static final String D_ID            = "id";
    private static final String D_STORE_NAME    = "store_name";
    private static final String D_ADDRESS       = "address";
    private static final String D_STATUS        = "status";
    private static final String D_FAILED_REASON = "failed_reason";

    // order_items table
    private static final String T_ITEMS      = "order_items";
    private static final String I_ID          = "id";
    private static final String I_DELIVERY_ID = "delivery_id";
    private static final String I_FLAVOR      = "flavor_name";
    private static final String I_QTY         = "quantity";

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (instance == null) {
            instance = new DatabaseHelper(ctx.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_DELIVERY + " (" +
                D_ID            + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                D_STORE_NAME    + " TEXT NOT NULL, " +
                D_ADDRESS       + " TEXT NOT NULL, " +
                D_STATUS        + " TEXT NOT NULL DEFAULT 'PENDING', " +
                D_FAILED_REASON + " TEXT" +
                ");");

        db.execSQL("CREATE TABLE " + T_ITEMS + " (" +
                I_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                I_DELIVERY_ID + " INTEGER NOT NULL, " +
                I_FLAVOR      + " TEXT NOT NULL, " +
                I_QTY         + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + I_DELIVERY_ID + ") REFERENCES " +
                T_DELIVERY + "(" + D_ID + ")" +
                ");");

        seedMockData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + T_DELIVERY);
        onCreate(db);
    }

    // ── Mock data ─────────────────────────────────────────────────────────────

    /**
     * Pre-populates 6 stores with multiple ice cream flavours each.
     * All start with status = PENDING.
     */
    private void seedMockData(SQLiteDatabase db) {

        // 1 – Sandy's Cafe
        long d1 = addDelivery(db, "Sandy's Cafe", "17 Obidiya Street, Irete Owerri");
        addItem(db, d1, "Vanilla Bean",     5);
        addItem(db, d1, "Chocolate Fudge",  3);
        addItem(db, d1, "Strawberry Swirl", 4);

        // 2 – The Grand Hotel
        long d2 = addDelivery(db, "Bukas Place", "45 Umuchima Avenue, GRA Phase 4");
        addItem(db, d2, "Vanilla Bean",    10);
        addItem(db, d2, "Cookies & Cream",  6);
        addItem(db, d2, "Mango Sorbet",     4);
        addItem(db, d2, "Caramel Crunch",   4);

        // 3 – Sunrise Groceries
        long d3 = addDelivery(db, "Sure Creamy Groceries", "9 Market Road, Rumuola");
        addItem(db, d3, "Chocolate Fudge",  8);
        addItem(db, d3, "Vanilla Bean",     6);
        addItem(db, d3, "Butter Pecan",     3);

        // 4 – Mama's Kitchen
        long d4 = addDelivery(db, "Papa's Supermarket", "33 Old Road, Old GRA");
        addItem(db, d4, "Strawberry Swirl",    4);
        addItem(db, d4, "Mint Chocolate Chip", 4);
        addItem(db, d4, "Pineapple Coconut",   2);

        // 5 – FreshMart Superstore
        long d5 = addDelivery(db, "FreshMart Superstore", "101 Aba Road, Rumuola Junction");
        addItem(db, d5, "Vanilla Bean",    12);
        addItem(db, d5, "Chocolate Fudge",  8);
        addItem(db, d5, "Cookies & Cream",  8);
        addItem(db, d5, "Mango Sorbet",     6);
        addItem(db, d5, "Caramel Crunch",   4);

        // 6 – Blue Ocean Bistro
        long d6 = addDelivery(db, "Blue Ocean Bistro", "22 Waterfront Drive, Trans-Amadi");
        addItem(db, d6, "Pineapple Coconut",   3);
        addItem(db, d6, "Mango Sorbet",        3);
        addItem(db, d6, "Mint Chocolate Chip", 2);
    }

    private long addDelivery(SQLiteDatabase db, String name, String address) {
        ContentValues cv = new ContentValues();
        cv.put(D_STORE_NAME, name);
        cv.put(D_ADDRESS,    address);
        cv.put(D_STATUS,     Delivery.STATUS_PENDING);
        return db.insert(T_DELIVERY, null, cv);
    }

    private void addItem(SQLiteDatabase db, long deliveryId, String flavor, int qty) {
        ContentValues cv = new ContentValues();
        cv.put(I_DELIVERY_ID, deliveryId);
        cv.put(I_FLAVOR,      flavor);
        cv.put(I_QTY,         qty);
        db.insert(T_ITEMS, null, cv);
    }

    // ── DAO methods ───────────────────────────────────────────────────────────

    /** Returns every delivery for today's list, with items populated. */
    public List<Delivery> getAllDeliveries() {
        List<Delivery> list = new ArrayList<>();
        SQLiteDatabase db   = getReadableDatabase();

        Cursor c = db.query(T_DELIVERY, null, null, null, null, null, D_ID + " ASC");
        if (c != null && c.moveToFirst()) {
            do {
                Delivery d = rowToDelivery(c);
                d.setItems(getItemsFor(db, d.getId()));
                list.add(d);
            } while (c.moveToNext());
            c.close();
        }
        return list;
    }

    /** Returns a single delivery by primary key, with items. */
    public Delivery getDeliveryById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(T_DELIVERY, null,
                D_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Delivery d = null;
        if (c != null && c.moveToFirst()) {
            d = rowToDelivery(c);
            d.setItems(getItemsFor(db, d.getId()));
            c.close();
        }
        return d;
    }

    /**
     * Persists a new status (and optional failure reason) for a delivery.
     * @return number of rows updated (1 = success)
     */
    public int updateStatus(int deliveryId, String status, String failedReason) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put(D_STATUS,        status);
        cv.put(D_FAILED_REASON, failedReason);
        return db.update(T_DELIVERY, cv,
                D_ID + " = ?", new String[]{String.valueOf(deliveryId)});
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Delivery rowToDelivery(Cursor c) {
        Delivery d = new Delivery();
        d.setId(          c.getInt(   c.getColumnIndexOrThrow(D_ID)));
        d.setStoreName(   c.getString(c.getColumnIndexOrThrow(D_STORE_NAME)));
        d.setAddress(     c.getString(c.getColumnIndexOrThrow(D_ADDRESS)));
        d.setStatus(      c.getString(c.getColumnIndexOrThrow(D_STATUS)));
        d.setFailedReason(c.getString(c.getColumnIndexOrThrow(D_FAILED_REASON)));
        return d;
    }

    private List<OrderItem> getItemsFor(SQLiteDatabase db, int deliveryId) {
        List<OrderItem> items = new ArrayList<>();
        Cursor c = db.query(T_ITEMS, null,
                I_DELIVERY_ID + " = ?", new String[]{String.valueOf(deliveryId)},
                null, null, I_ID + " ASC");

        if (c != null && c.moveToFirst()) {
            do {
                OrderItem item = new OrderItem();
                item.setId(        c.getInt(   c.getColumnIndexOrThrow(I_ID)));
                item.setDeliveryId(c.getInt(   c.getColumnIndexOrThrow(I_DELIVERY_ID)));
                item.setFlavorName(c.getString(c.getColumnIndexOrThrow(I_FLAVOR)));
                item.setQuantity(  c.getInt(   c.getColumnIndexOrThrow(I_QTY)));
                items.add(item);
            } while (c.moveToNext());
            c.close();
        }
        return items;
    }
}
