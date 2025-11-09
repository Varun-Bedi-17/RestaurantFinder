package com.example.restrauntfinder.di

import android.content.Context
import androidx.room.Room
import com.example.restrauntfinder.data.api.APIUtils
import com.example.restrauntfinder.data.api.PlacesApi
import com.example.restrauntfinder.data.local.MyDatabase
import com.example.restrauntfinder.data.repositories.AuthRepository
import com.example.restrauntfinder.data.repositories.RestaurantRepository
import com.example.restrauntfinder.presentation.viewmodels.AuthViewModel
import com.example.restrauntfinder.presentation.viewmodels.RestaurantViewModel
import com.example.restrauntfinder.utils.NetworkUtils
import com.example.restrauntfinder.utils.PreferencesManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val module = module {

    // OkHTTP
    single {
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)
        OkHttpClient.Builder().addInterceptor(logging).build()
    }

    // Retrofit
    single {
        Retrofit.Builder()
            .baseUrl(APIUtils.API_BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PlacesApi::class.java)
    }

    // Room
    single {
        Room.databaseBuilder(
            androidContext(),
            MyDatabase::class.java,
            "app_db"
        ).build()
    }

    // Shared Pref
    single {
        val sharedPreferences = androidContext().getSharedPreferences(
            "app_prefs", // file name (you can rename as you want)
            Context.MODE_PRIVATE // private to your app
        )
        PreferencesManager(sharedPreferences)
    }

    // DAO
    single { get<MyDatabase>().restaurantDao() }
    single { get<MyDatabase>().reviewDao() }
    single { get<MyDatabase>().blockedDao() }
    single { get<MyDatabase>().userDao() }

    // Repos
    single { RestaurantRepository(get(), get(), get(), get(), get(), get()) }
    single { AuthRepository(get(), get()) }

    // Utils
    single { NetworkUtils(androidContext()) }

    // ViewModels
    viewModel { AuthViewModel(get()) }
    viewModel { RestaurantViewModel(get()) }
}