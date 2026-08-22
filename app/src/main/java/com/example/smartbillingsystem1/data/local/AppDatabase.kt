package com.example.smartbillingsystem1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartbillingsystem1.data.local.dao.OrderDao
import com.example.smartbillingsystem1.data.local.dao.ProductDao
import com.example.smartbillingsystem1.data.local.entity.OrderEntity
import com.example.smartbillingsystem1.data.local.entity.OrderItemEntity
import com.example.smartbillingsystem1.data.local.entity.ProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_billing_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialProducts(database.productDao())
                    }
                }
            }

            private suspend fun populateInitialProducts(productDao: ProductDao) {
                val sampleProducts = listOf(
                    // 0% GST Items (Fresh Produce, Unpackaged staples)
                    ProductEntity(name = "Organic Fresh Milk 1L", price = 65.0, stockQuantity = 30, category = "Dairy & Bakery", gstRate = 0.0, barcode = "8901001"),
                    ProductEntity(name = "Fresh Farm Eggs (12 pcs)", price = 90.0, stockQuantity = 25, category = "Dairy & Bakery", gstRate = 0.0, barcode = "8901002"),
                    ProductEntity(name = "Basmati Rice 5kg", price = 480.0, stockQuantity = 15, category = "Groceries", gstRate = 0.0, barcode = "8901003"),
                    ProductEntity(name = "Whole Wheat Atta 5kg", price = 240.0, stockQuantity = 20, category = "Groceries", gstRate = 0.0, barcode = "8901004"),

                    // 5% GST Items (Packaged Food, Spices, Tea, Sugar)
                    ProductEntity(name = "Premium Assam Tea 500g", price = 290.0, stockQuantity = 18, category = "Beverages", gstRate = 5.0, barcode = "8901005"),
                    ProductEntity(name = "Sunflower Cooking Oil 1L", price = 160.0, stockQuantity = 22, category = "Groceries", gstRate = 5.0, barcode = "8901006"),
                    ProductEntity(name = "Refined White Sugar 1kg", price = 48.0, stockQuantity = 40, category = "Groceries", gstRate = 5.0, barcode = "8901007"),
                    ProductEntity(name = "Turmeric Powder 200g", price = 65.0, stockQuantity = 3, category = "Groceries", gstRate = 5.0, barcode = "8901008"), // low stock

                    // 12% GST Items (Butter, Cheese, Fruit Juices, Apparel < 1000)
                    ProductEntity(name = "Salted Butter 500g", price = 275.0, stockQuantity = 14, category = "Dairy & Bakery", gstRate = 12.0, barcode = "8901009"),
                    ProductEntity(name = "Real Fruit Juice 1L", price = 135.0, stockQuantity = 16, category = "Beverages", gstRate = 12.0, barcode = "8901010"),
                    ProductEntity(name = "Cotton Crewneck T-Shirt", price = 599.0, stockQuantity = 12, category = "Apparel", gstRate = 12.0, barcode = "8901011"),
                    ProductEntity(name = "Almond & Cashew Mix 250g", price = 340.0, stockQuantity = 4, category = "Snacks", gstRate = 12.0, barcode = "8901012"), // low stock

                    // 18% GST Items (Biscuits, Personal care, Electronics accessories)
                    ProductEntity(name = "Dark Chocolate Cookies 300g", price = 120.0, stockQuantity = 35, category = "Snacks", gstRate = 18.0, barcode = "8901013"),
                    ProductEntity(name = "Herbal Shampoo 400ml", price = 350.0, stockQuantity = 10, category = "Personal Care", gstRate = 18.0, barcode = "8901014"),
                    ProductEntity(name = "USB-C Fast Charging Cable", price = 450.0, stockQuantity = 8, category = "Electronics", gstRate = 18.0, barcode = "8901015"),
                    ProductEntity(name = "Wireless Bluetooth Earbuds", price = 1499.0, stockQuantity = 6, category = "Electronics", gstRate = 18.0, barcode = "8901016"),

                    // 28% GST Items (Carbonated Soft Drinks, Luxury/Automotive)
                    ProductEntity(name = "Carbonated Soda Can 330ml", price = 40.0, stockQuantity = 50, category = "Beverages", gstRate = 28.0, barcode = "8901017"),
                    ProductEntity(name = "Energy Drink 250ml", price = 125.0, stockQuantity = 2, category = "Beverages", gstRate = 28.0, barcode = "8901018") // low stock
                )
                productDao.insertProducts(sampleProducts)
            }
        }
    }
}
