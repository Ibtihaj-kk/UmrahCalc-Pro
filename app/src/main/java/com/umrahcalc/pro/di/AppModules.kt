package com.umrahcalc.pro.di

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.local.dao.CalendarEventDao
import com.umrahcalc.pro.data.local.dao.HotelMakkahSnapshotDao
import com.umrahcalc.pro.data.local.dao.HotelMadinahSnapshotDao
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotDao
import com.umrahcalc.pro.data.local.dao.QuoteStatusHistoryDao
import com.umrahcalc.pro.data.local.dao.TransportSnapshotDao
import com.umrahcalc.pro.data.local.dao.TemplatesDao
import com.umrahcalc.pro.data.local.dao.TransportsDao
import com.umrahcalc.pro.data.local.dao.UsersDao
import com.umrahcalc.pro.data.local.database.AppDatabase
import com.umrahcalc.pro.data.local.database.AppDatabaseProvider
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.Templates
import com.umrahcalc.pro.data.model.User
import com.umrahcalc.pro.data.repository.CalendarRepository
import com.umrahcalc.pro.data.repository.QuotesRepository
import com.umrahcalc.pro.data.repository.TemplatesRepository
import com.umrahcalc.pro.data.repository.UsersRepository
import com.umrahcalc.pro.data.repository.UserRepository
import com.umrahcalc.pro.data.repository.UserRepositoryImpl
import com.umrahcalc.pro.data.repository.CloudSyncManager
import com.umrahcalc.pro.domain.QuoteCalculator
import com.umrahcalc.pro.domain.QuoteFactory
import com.umrahcalc.pro.domain.QuoteValidator
import com.umrahcalc.pro.domain.TemplateValidator
import com.umrahcalc.pro.presentation.viewmodel.CalendarViewModel
import com.umrahcalc.pro.presentation.viewmodel.DashboardViewModel
import com.umrahcalc.pro.presentation.viewmodel.ProfitViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuoteViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuotesListViewModel
import com.umrahcalc.pro.presentation.viewmodel.ShareViewModel
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import com.umrahcalc.pro.presentation.viewmodel.UserViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.AuthStateListener
import io.github.jan.supabase.providers.Email
import io.github.jan.supabase.providers.Google
import io.github.jan.supabase.SupabaseOptions
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import java.net.URL
import java.util.concurrent.TimeUnit

object AppModules {

    private const val SUPABASE_URL = "https://.supabase.co"
    private const val SUPABASE_ANON_KEY = "your-supabase-anon-key"

    fun provideSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences("umrahcalc_prefs", Context.MODE_PRIVATE)
    }

    fun provideEncryptedSharedPreferences(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            MasterKey.DEFAULT_MASTER_KEY_ALIAS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

      fun provideSupabaseClient(context: Context): SupabaseClient {
          val supabaseUrl = try {
              val prefs = provideSharedPreferences(context)
              prefs.getString("supabase_url", SUPABASE_URL) ?: SUPABASE_URL
          } catch (e: Exception) {
              SUPABASE_URL
          }

          val supabaseKey = try {
              val prefs = provideEncryptedSharedPreferences(context)
              prefs.getString("supabase_anon_key", SUPABASE_ANON_KEY) ?: SUPABASE_ANON_KEY
          } catch (e: Exception) {
              SUPABASE_ANON_KEY
          }

          val client = createSupabaseClient(
              supabaseUrl = supabaseUrl,
              supabaseKey = supabaseKey
          ) {
              httpClient = OkHttpClient.Builder()
                  .connectTimeout(30, TimeUnit.SECONDS)
                  .readTimeout(30, TimeUnit.SECONDS)
                  .writeTimeout(30, TimeUnit.SECONDS)
                  .build()
          }
          client.auth.addAuthStateListener { state ->
              val prefs = provideSharedPreferences(context)
              prefs.edit().putString("session_token", state.session?.toJson() ?: "").apply()
          }
          return client
      }

    fun provideUsersRepository(context: Context): UsersRepository {
        return UsersRepository(
            usersDao = provideUsersDao(context),
            supabaseClient = provideSupabaseClient(context)
        )
    }

    fun provideQuotesRepository(context: Context): QuotesRepository {
        return QuotesRepository(
            quotesDao = provideQuotesDao(context),
            quoteSnapshotDao = provideQuoteSnapshotDao(context),
            transportSnapshotDao = provideTransportSnapshotDao(context),
            hotelMakkahSnapshotDao = provideHotelMakkahSnapshotDao(context),
            hotelMadinahSnapshotDao = provideHotelMadinahSnapshotDao(context),
            quoteStatusHistoryDao = provideQuoteStatusHistoryDao(context),
            templatesDao = provideTemplatesDao(context),
            transportsDao = provideTransportsDao(context),
            calendarDao = provideCalendarDao(context),
            supabaseClient = provideSupabaseClient(context),
            gson = Gson()
        )
    }

    fun provideCalendarRepository(context: Context): CalendarRepository {
        return CalendarRepository(
            calendarDao = provideCalendarDao(context),
            quotesDao = provideQuotesDao(context),
            supabaseClient = provideSupabaseClient(context)
        )
    }

    fun provideTemplatesRepository(context: Context): TemplatesRepository {
        return TemplatesRepository(
            templatesDao = provideTemplatesDao(context),
            transportsDao = provideTransportsDao(context),
            hotelMakkahSnapshotDao = provideHotelMakkahSnapshotDao(context),
            hotelMadinahSnapshotDao = provideHotelMadinahSnapshotDao(context),
            quoteSnapshotDao = provideQuoteSnapshotDao(context),
            quoteStatusHistoryDao = provideQuoteStatusHistoryDao(context),
            calendarDao = provideCalendarDao(context),
            supabaseClient = provideSupabaseClient(context),
            gson = Gson()
        )
    }

    fun provideQuoteCalculator(): QuoteCalculator {
        return QuoteCalculator()
    }

    fun provideQuoteValidator(): QuoteValidator {
        return QuoteValidator()
    }

    fun provideQuoteFactory(): QuoteFactory {
        return QuoteFactory()
    }

    fun provideTemplateValidator(): TemplateValidator {
        return TemplateValidator()
    }


    fun provideAuthRepository(context: Context): com.umrahcalc.pro.data.repository.AuthRepository {
        return com.umrahcalc.pro.data.repository.AuthRepositoryImpl(
            usersDao = provideUsersDao(context),
            supabaseClient = provideSupabaseClient(context)
        )
    }

    fun provideUserRepository(context: Context): UserRepository {
        return UserRepositoryImpl(
            firebaseAuth = com.google.firebase.auth.FirebaseAuth.getInstance(),
            firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance(),
            context = context
        )
    }

    fun provideCloudSyncManager(context: Context): CloudSyncManager {
        return CloudSyncManager(
            context = context,
            firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance(),
            userRepository = provideUserRepository(context)
        )
    }

    fun provideCalendarViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                    return CalendarViewModel(
                        calendarRepository = provideCalendarRepository(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideDashboardViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                    return DashboardViewModel(
                        quotesRepository = provideQuotesRepository(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideProfitViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ProfitViewModel::class.java)) {
                    return ProfitViewModel(
                        quotesRepository = provideQuotesRepository(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideQuotesListViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuotesListViewModel::class.java)) {
                    return QuotesListViewModel(
                        quotesRepository = provideQuotesRepository(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideQuoteViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuoteViewModel::class.java)) {
                    return QuoteViewModel(
                        quoteRepository = provideQuotesRepository(context),
                        quoteCalculator = provideQuoteCalculator(),
                        quoteValidator = provideQuoteValidator(),
                        quoteFactory = provideQuoteFactory(),
                        cloudSyncManager = provideCloudSyncManager(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideTemplateViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TemplateViewModel::class.java)) {
                    return TemplateViewModel(
                        templatesRepository = provideTemplatesRepository(context),
                        quoteFactory = provideQuoteFactory(),
                        templateValidator = provideTemplateValidator()
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideUserViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
                    return UserViewModel(
                        authRepository = provideAuthRepository(context)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    private fun provideUsersDao(context: Context): UsersDao {
        return AppDatabaseProvider.getDatabase(context).usersDao()
    }

    private fun provideQuotesDao(context: Context): com.umrahcalc.pro.data.local.dao.QuotesDao {
        return AppDatabaseProvider.getDatabase(context).quotesDao()
    }

    private fun provideQuoteSnapshotDao(context: Context): QuoteSnapshotDao {
        return AppDatabaseProvider.getDatabase(context).quoteSnapshotDao()
    }

    private fun provideTransportSnapshotDao(context: Context): TransportSnapshotDao {
        return AppDatabaseProvider.getDatabase(context).transportSnapshotDao()
    }

    private fun provideHotelMakkahSnapshotDao(context: Context): HotelMakkahSnapshotDao {
        return AppDatabaseProvider.getDatabase(context).hotelMakkahSnapshotDao()
    }

    private fun provideHotelMadinahSnapshotDao(context: Context): HotelMadinahSnapshotDao {
        return AppDatabaseProvider.getDatabase(context).hotelMadinahSnapshotDao()
    }

    private fun provideQuoteStatusHistoryDao(context: Context): QuoteStatusHistoryDao {
        return AppDatabaseProvider.getDatabase(context).quoteStatusHistoryDao()
    }

    private fun provideTemplatesDao(context: Context): TemplatesDao {
        return AppDatabaseProvider.getDatabase(context).templatesDao()
    }

    private fun provideTransportsDao(context: Context): TransportsDao {
        return AppDatabaseProvider.getDatabase(context).transportsDao()
    }

    private fun provideCalendarDao(context: Context): CalendarEventDao {
        return AppDatabaseProvider.getDatabase(context).calendarEventDao()
    }
}

object SupabaseModule {
    val defaultSerializersModule = io.github.jan.supabase.serializers.serializersModule
}

