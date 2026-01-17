package com.mustafa.mycoffeeshopapp.di

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.room.Room
import com.mustafa.mycoffeeshopapp.BuildConfig
import com.mustafa.mycoffeeshopapp.data.local.AppDatabase
import com.mustafa.mycoffeeshopapp.data.local.dao.CartDao
import com.mustafa.mycoffeeshopapp.data.local.dao.MenuDao
import com.mustafa.mycoffeeshopapp.data.local.dao.OrderDao
import com.mustafa.mycoffeeshopapp.data.repository.AuthRepository
import com.mustafa.mycoffeeshopapp.data.repository.CartRepository
import com.mustafa.mycoffeeshopapp.data.repository.MenuRepository
import com.mustafa.mycoffeeshopapp.data.repository.OrderRepository
import com.mustafa.mycoffeeshopapp.data.service.GeminiAIService
import com.mustafa.mycoffeeshopapp.data.service.RecommendationService
import com.mustafa.mycoffeeshopapp.data.service.WaitTimeEstimator
import com.mustafa.mycoffeeshopapp.data.service.WeatherApiService
import com.mustafa.mycoffeeshopapp.data.service.WeatherService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideAppDatabase(application: Application): AppDatabase {
        return Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "coffee_shop_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMenuDao(database: AppDatabase): MenuDao = database.menuDao()

    @Provides
    @Singleton
    fun provideCartDao(database: AppDatabase): CartDao = database.cartDao()

    @Provides
    @Singleton
    fun provideOrderDao(database: AppDatabase): OrderDao = database.orderDao()

    @Provides
    @Singleton
    fun provideAuthRepository(firebaseAuth: FirebaseAuth): AuthRepository {
        return AuthRepository(firebaseAuth)
    }

    @Provides
    @Singleton
    fun provideMenuRepository(
        menuDao: MenuDao,
        firestore: FirebaseFirestore
    ): MenuRepository {
        return MenuRepository(menuDao, firestore)
    }

    @Provides
    @Singleton
    fun provideCartRepository(
        cartDao: CartDao,
        menuDao: MenuDao
    ): CartRepository {
        return CartRepository(cartDao, menuDao)
    }

    @Provides
    @Singleton
    fun provideOrderRepository(
        orderDao: OrderDao,
        firestore: FirebaseFirestore
    ): OrderRepository {
        return OrderRepository(orderDao, firestore)
    }

    @Provides
    @Singleton
    fun provideGeminiAIService(): GeminiAIService {
        val service = GeminiAIService()
        // Initialize with API key from BuildConfig
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "YOUR_GEMINI_API_KEY" && apiKey != "\"YOUR_GEMINI_API_KEY\"") {
            service.initialize(apiKey)
        }
        return service
    }

    @Provides
    @Singleton
    fun provideRecommendationService(): RecommendationService {
        return RecommendationService()
    }

    @Provides
    @Singleton
    fun provideWaitTimeEstimator(): WaitTimeEstimator {
        return WaitTimeEstimator()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApiService(retrofit: Retrofit): WeatherApiService {
        return retrofit.create(WeatherApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherService(weatherApi: WeatherApiService): WeatherService {
        return WeatherService(weatherApi)
    }
}
