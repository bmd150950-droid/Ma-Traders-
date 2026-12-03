package com.msmstraders.pricebook;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class PriceDb extends SQLiteOpenHelper {

    public PriceDb(Context context) {
        super(context, "ms_ma_traders.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "brand TEXT," +
                "size TEXT," +
                "unit TEXT," +
                "category TEXT," +
                "price REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public long save(Product p) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", p.name);
        v.put("brand", p.brand);
        v.put("size", p.size);
        v.put("unit", p.unit);
        v.put("category", p.category);
        v.put("price", p.price);

        if (p.id == 0) {
            return db.insert("products", null, v);
        } else {
            db.update("products", v, "id=?",
                    new String[]{String.valueOf(p.id)});
            return p.id;
        }
    }

    public List<Product> search(String query) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String q = "%" + query + "%";
        Cursor c = db.rawQuery(
                "SELECT * FROM products WHERE name LIKE ? " +
                "OR brand LIKE ? OR size LIKE ? OR category LIKE ? " +
                "ORDER BY name COLLATE NOCASE",
                new String[]{q, q, q, q});

        try {
            while (c.moveToNext()) {
                Product p = new Product();
                p.id = c.getLong(0);
                p.name = c.getString(1);
                p.brand = c.getString(2);
                p.size = c.getString(3);
                p.unit = c.getString(4);
                p.category = c.getString(5);
                p.price = c.getDouble(6);
                list.add(p);
            }
        } finally {
            c.close();
        }
        return list;
    }

    public void delete(long id) {
        getWritableDatabase().delete(
                "products", "id=?",
                new String[]{String.valueOf(id)});
    }
}
