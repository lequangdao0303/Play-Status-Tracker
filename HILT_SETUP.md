# Dagger Hilt Integration Guide: Play Status Tracker

This guide details how to migrate the "Play Status Tracker" application from the pre-configured sandbox Service Locator (`AppContainer.kt`) to **Dagger Hilt** in your local Android Studio environment.

---

## Step 1: Version Catalog Configuration (`gradle/libs.versions.toml`)

Add the hilt version and library definitions in your `libs.versions.toml` file:

```toml
[versions]
# Add hilt version
hilt = "2.51.1" # or latest compatible with your Kotlin version

[libraries]
# Hilt dependencies
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.2.0" }

[plugins]
# Hilt Gradle plugin
hilt-gradle = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

---

## Step 2: Project-Level Build File (`build.gradle.kts`)

Apply the hilt Gradle plugin in the top-level plugins block:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.hilt.gradle) apply false // Apply Hilt plugin globally
}
```

---

## Step 3: App-Level Build File (`app/build.gradle.kts`)

Apply the hilt plugin and add the compiler/runtime dependencies:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.hilt.gradle) // Apply Hilt plugin here
}

android {
    // ...
}

dependencies {
    // ... Room & other dependencies ...

    // Dagger Hilt Runtime & Compiler
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler) // Use KSP instead of KAPT

    // Hilt Navigation Integration for Jetpack Compose
    implementation(libs.androidx.hilt.navigation.compose)
}
```

---

## Step 4: Application Class Setup (`PlayStatusTrackerApp.kt`)

Annotate your Application class with `@HiltAndroidApp` and clean up the manual container:

```kotlin
package com.example

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PlayStatusTrackerApp : Application() {
    // No manual container code needed here anymore!
}
```

---

## Step 5: Create the Hilt Dependency Module (`di/AppModule.kt`)

Create a dedicated Hilt Module to satisfy interfaces and inject singletons like the Room database and Retrofit:

```kotlin
package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDao
import com.example.data.local.AppDatabase
import com.example.data.remote.PlayConsoleApi
import com.example.data.repository.AppRepositoryImpl
import com.example.domain.repository.AppRepository
import com.example.domain.usecase.GetAppStatusUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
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
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun providePlayConsoleApi(okHttpClient: OkHttpClient): PlayConsoleApi {
        return Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(PlayConsoleApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "play_status_tracker.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideAppDao(database: AppDatabase): AppDao {
        return database.appDao()
    }

    @Provides
    @Singleton
    fun provideAppRepository(
        appDao: AppDao,
        playConsoleApi: PlayConsoleApi,
        okHttpClient: OkHttpClient
    ): AppRepository {
        return AppRepositoryImpl(appDao, playConsoleApi, okHttpClient)
    }

    @Provides
    @Singleton
    fun provideGetAppStatusUseCase(repository: AppRepository): GetAppStatusUseCase {
        return GetAppStatusUseCase(repository)
    }
}
```

---

## Step 6: Update ViewModels to use `@HiltViewModel`

Annotate your ViewModels with `@HiltViewModel` and replace constructor parameters with `@Inject constructor`:

### DashboardViewModel Example:
```kotlin
package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import com.example.domain.repository.AppRepository
import com.example.domain.usecase.GetAppStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: AppRepository,
    private val getAppStatusUseCase: GetAppStatusUseCase
) : ViewModel() {
    // ... ViewModel logic remains exactly the same ...
}
```

Apply this same annotation structure (`@HiltViewModel` and `@Inject constructor`) to `AppDetailViewModel`, `AddAppViewModel`, `SettingsViewModel`, and `ActivityLogViewModel`.

---

## Step 7: Enable Entry Point in Activity & Inject ViewModels (`MainActivity.kt`)

Annotate `MainActivity` with `@AndroidEntryPoint` and use `hiltViewModel()` from the `androidx.hilt.navigation.compose` library to instantiate ViewModels in Compose:

```kotlin
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.hilt.navigation.compose.hiltViewModel // Import hiltViewModel()
import dagger.hilt.android.AndroidEntryPoint
import com.example.ui.dashboard.DashboardViewModel

@AndroidEntryPoint // Annotate entry point
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    // ... Navigation Graph definition ...
    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            // Simply call hiltViewModel() instead of passing our manual factory!
            val dashboardViewModel: DashboardViewModel = hiltViewModel()
            DashboardScreen(
                viewModel = dashboardViewModel,
                onAddAppClick = { navController.navigate("add_app") },
                // ...
            )
        }
        // Repeat hiltViewModel() instantiation for settings, detail, and add screens!
    }
}
```

## Step 8: Clean Up Old Manual Injection files

You are now free to safely delete `com/example/ui/ViewModelProvider.kt` and `com/example/di/AppContainer.kt` from your codebase!
