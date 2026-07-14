package com.example.phoneshopsm.data.repository

import com.example.phoneshopsm.data.local.dao.BrandDao
import com.example.phoneshopsm.data.local.entity.Brand
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrandRepository @Inject constructor(
    private val brandDao: BrandDao
) {
    fun getAllBrands(): Flow<List<Brand>> = brandDao.getAllBrands()

    suspend fun getBrandById(id: Int): Brand? = brandDao.getBrandById(id)

    suspend fun insertBrand(brand: Brand) {
        brandDao.insertBrand(brand)
    }

    suspend fun updateBrand(brand: Brand) {
        brandDao.updateBrand(brand)
    }

    suspend fun deleteBrand(brand: Brand) {
        brandDao.deleteBrand(brand)
    }
}
