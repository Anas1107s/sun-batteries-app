package com.anas.sunbatteries.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.anas.sunbatteries.data.model.Product

class LocalDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    if (isLayoutPreview(context)) null else DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    private val mIsPreview = isLayoutPreview(context)

    companion object {
        private const val DATABASE_NAME = "sunbatteries.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_USER = "user_profile"
        private const val COLUMN_UID = "uid"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_ADDRESS = "address"

        private const val TABLE_RECENT = "recently_viewed"
        private const val COLUMN_PROD_ID = "product_id"
        private const val COLUMN_PROD_NAME = "name"
        private const val COLUMN_PROD_PRICE = "price"
        private const val COLUMN_PROD_CAT = "category"
        private const val COLUMN_PROD_IMG = "image"
        private const val COLUMN_VIEWED_AT = "viewed_at"

        private fun isLayoutPreview(context: Context): Boolean {
            return try {
                context.javaClass.name.contains("layoutlib", ignoreCase = true) ||
                        context.javaClass.name.contains("mock", ignoreCase = true) ||
                        context.packageName == "android"
            } catch (e: Exception) {
                true
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_USER (
                $COLUMN_UID TEXT PRIMARY KEY,
                $COLUMN_NAME TEXT,
                $COLUMN_EMAIL TEXT,
                $COLUMN_PHONE TEXT,
                $COLUMN_ADDRESS TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)

        val createRecentTable = """
            CREATE TABLE $TABLE_RECENT (
                $COLUMN_PROD_ID TEXT PRIMARY KEY,
                $COLUMN_PROD_NAME TEXT,
                $COLUMN_PROD_PRICE REAL,
                $COLUMN_PROD_CAT TEXT,
                $COLUMN_PROD_IMG TEXT,
                $COLUMN_VIEWED_AT INTEGER
            )
        """.trimIndent()
        db.execSQL(createRecentTable)

        if (mIsPreview) {
            insertMockPreviewData(db)
        }
    }

    private fun insertMockPreviewData(db: SQLiteDatabase) {
        try {
            // Seed profile
            val userValues = ContentValues().apply {
                put(COLUMN_UID, "preview_uid")
                put(COLUMN_NAME, "John Doe (Demo)")
                put(COLUMN_EMAIL, "john.doe@example.com")
                put(COLUMN_PHONE, "+91 98765 43210")
                put(COLUMN_ADDRESS, "123, Solar Way, Sunlight City, India")
            }
            db.insert(TABLE_USER, null, userValues)

            // Seed recently viewed
            val sampleRecent = listOf(
                Product("p1", "SunMax 150Ah Tubular Battery", "Heavy-duty deep cycle tubular battery.", 15499.0, "12V, C10, Warranty: 60M", 15, "Battery", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
                Product("p2", "VoltSync 1100VA Inverter", "Smart pure sine wave UPS.", 8299.0, "1100VA, 12V DC Input", 12, "Inverter", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEU6gvr///9729VzAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC")
            )

            for (prod in sampleRecent) {
                val prodValues = ContentValues().apply {
                    put(COLUMN_PROD_ID, prod.id)
                    put(COLUMN_PROD_NAME, prod.name)
                    put(COLUMN_PROD_PRICE, prod.price)
                    put(COLUMN_PROD_CAT, prod.category)
                    put(COLUMN_PROD_IMG, prod.image)
                    put(COLUMN_VIEWED_AT, System.currentTimeMillis() - 1000)
                }
                db.insert(TABLE_RECENT, null, prodValues)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECENT")
        onCreate(db)
    }

    fun insertUserProfile(user: UserEntity) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_UID, user.uid)
                put(COLUMN_NAME, user.name)
                put(COLUMN_EMAIL, user.email)
                put(COLUMN_PHONE, user.phoneNumber)
                put(COLUMN_ADDRESS, user.address)
            }
            db.insertWithOnConflict(TABLE_USER, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearUserProfile() {
        try {
            val db = writableDatabase
            db.delete(TABLE_USER, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getUserProfile(): UserEntity? {
        return try {
            val db = readableDatabase
            val cursor = db.query(TABLE_USER, null, null, null, null, null, null)
            var user: UserEntity? = null
            if (cursor.moveToFirst()) {
                val uid = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                val email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE))
                val address = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ADDRESS))
                user = UserEntity(uid, name, email, phone, address)
            }
            cursor.close()
            user
        } catch (e: Exception) {
            if (mIsPreview) {
                UserEntity("preview_uid", "John Doe (Demo)", "john.doe@example.com", "+91 98765 43210", "123, Solar Way, Sunlight City, India")
            } else {
                null
            }
        }
    }

    fun insertRecentlyViewed(product: Product) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_PROD_ID, product.id)
                put(COLUMN_PROD_NAME, product.name)
                put(COLUMN_PROD_PRICE, product.price)
                put(COLUMN_PROD_CAT, product.category)
                put(COLUMN_PROD_IMG, product.image)
                put(COLUMN_VIEWED_AT, System.currentTimeMillis())
            }
            db.insertWithOnConflict(TABLE_RECENT, null, values, SQLiteDatabase.CONFLICT_REPLACE)

            db.execSQL("""
                DELETE FROM $TABLE_RECENT 
                WHERE $COLUMN_PROD_ID NOT IN (
                    SELECT $COLUMN_PROD_ID FROM $TABLE_RECENT 
                    ORDER BY $COLUMN_VIEWED_AT DESC LIMIT 10
                )
            """.trimIndent())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getRecentlyViewed(): List<Product> {
        return try {
            val db = readableDatabase
            val cursor = db.query(
                TABLE_RECENT,
                null,
                null,
                null,
                null,
                null,
                "$COLUMN_VIEWED_AT DESC",
                "10"
            )
            val list = mutableListOf<Product>()
            while (cursor.moveToNext()) {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROD_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROD_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PROD_PRICE))
                val cat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROD_CAT))
                val img = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROD_IMG))
                list.add(Product(
                    id = id,
                    name = name,
                    price = price,
                    category = cat,
                    image = img
                ))
            }
            cursor.close()
            list
        } catch (e: Exception) {
            if (mIsPreview) {
                listOf(
                    Product("p1", "SunMax 150Ah Tubular Battery", "Heavy-duty deep cycle tubular battery.", 15499.0, "12V, C10, Warranty: 60M", 15, "Battery", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"),
                    Product("p2", "VoltSync 1100VA Inverter", "Smart pure sine wave UPS.", 8299.0, "1100VA, 12V DC Input", 12, "Inverter", "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEU6gvr///9729VzAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC")
                )
            } else {
                emptyList()
            }
        }
    }

    fun clearRecentlyViewed() {
        try {
            val db = writableDatabase
            db.delete(TABLE_RECENT, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
