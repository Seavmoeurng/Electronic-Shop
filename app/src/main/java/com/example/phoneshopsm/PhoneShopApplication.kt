package com.example.phoneshopsm

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt-enabled Application class.
 * This triggers Hilt's code generation and serves as the application-level DI component.
 */
@HiltAndroidApp
class PhoneShopApplication : Application()
