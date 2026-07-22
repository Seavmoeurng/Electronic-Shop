package com.example.phoneshopsm.di

import android.content.Context
import androidx.room.Room
import com.example.phoneshopsm.data.local.AppDatabase
import com.example.phoneshopsm.data.local.dao.BrandDao
import com.example.phoneshopsm.data.local.dao.CategoryDao
import com.example.phoneshopsm.data.local.dao.CustomerDao
import com.example.phoneshopsm.data.local.dao.ProductDao
import com.example.phoneshopsm.data.local.dao.PurchaseDao
import com.example.phoneshopsm.data.local.dao.SaleDao
import com.example.phoneshopsm.data.local.dao.ShiftDao
import com.example.phoneshopsm.data.local.dao.SupplierDao
import com.example.phoneshopsm.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "phoneshopsm_db"
        )
        .fallbackToDestructiveMigration() // Incrementing version for Shift support
        .build()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideBrandDao(database: AppDatabase): BrandDao {
        return database.brandDao()
    }

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao {
        return database.productDao()
    }

    @Provides
    fun provideCustomerDao(database: AppDatabase): CustomerDao {
        return database.customerDao()
    }

    @Provides
    fun provideSupplierDao(database: AppDatabase): SupplierDao {
        return database.supplierDao()
    }

    @Provides
    fun providePurchaseDao(database: AppDatabase): PurchaseDao {
        return database.purchaseDao()
    }

    @Provides
    fun provideSaleDao(database: AppDatabase): SaleDao {
        return database.saleDao()
    }

    @Provides
    fun provideShiftDao(database: AppDatabase): ShiftDao {
        return database.shiftDao()
    }
}
