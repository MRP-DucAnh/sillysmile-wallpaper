import java.text.SimpleDateFormat
import java.util.Date
import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.kapt")
    id("kotlin-parcelize")
    id("kotlin-kapt")
//    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("com.google.gms.google-services")
//    id("com.google.gms.google-services")
}

//val adsConfig = rootProject.file("adsconfig.properties")
//val adsConfigProperties = Properties()
//adsConfigProperties.load(FileInputStream(adsConfig))

android {
    namespace = "com.afica.wallpaper"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.soraso.silly.smile.live.wallpaper"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }

        multiDexEnabled = true

        val formattedDate = SimpleDateFormat("MM.dd.yyyy").format(Date())
        base.archivesBaseName = "SillySmileLiveWallpaper_v${versionName}(${versionCode})_${formattedDate}"

    }

    signingConfigs {
        create("release"){
            storeFile = file("key/sillysmile.jks")
            storePassword = "Affica123456"
            keyAlias = "Affica"
            keyPassword = "Affica123456"
        }
    }


    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs["release"]
        }

        debug {

            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
// sửa lỗi ngôn ngữ
    bundle {
        language {
            enableSplit = false
        }
    }


    buildFeatures {
        compose = false
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    kotlin {
        jvmToolchain(17)
    }

    lint {
        disable.addAll(
            hashSetOf(
                "ContentDescription",
                "HardcodedText",
                "SpUsage",
                "KotlinNullnessAnnotation",
                "NotifyDataSetChanged",
                "SetTextI18n",
                "DefaultLocale",
                "GradleDynamicVersion",
                "CustomSplashScreen",
                "ClickableViewAccessibility",
                "LockedOrientationActivity",
                "StaticFieldLeak"
            )
        )
    }

//    flavorDimensions +="default"
//    productFlavors {
//        create("appDebug") {
//            manifestPlaceholders["ad_app_id"] = "ca-app-pub-3940256099942544~3347511713"
//
//            buildConfigField("String", "inter_splash", adsConfigProperties.getProperty("inter_splash_debug"))
//            buildConfigField("String", "inter_splash_2f", adsConfigProperties.getProperty("inter_splash_2f_debug"))
//            buildConfigField("String", "native_language_1_1", adsConfigProperties.getProperty("native_language_1_1_debug"))
//            buildConfigField("String", "native_language_1_2", adsConfigProperties.getProperty("native_language_1_2_debug"))
//            buildConfigField("String", "native_onboarding1_1", adsConfigProperties.getProperty("native_onboarding1_1_debug"))
//            buildConfigField("String", "native_onboarding1_2", adsConfigProperties.getProperty("native_onboarding1_2_debug"))
//            buildConfigField("String", "appopen_resume", adsConfigProperties.getProperty("appopen_resume_debug"))
//            buildConfigField("String", "inter_home", adsConfigProperties.getProperty("inter_home_debug"))
//            buildConfigField("String", "native_feature", adsConfigProperties.getProperty("native_feature_debug"))
//            buildConfigField("String", "banner_splash", adsConfigProperties.getProperty("banner_splash_debug"))
//            buildConfigField("String", "native_full_screen", adsConfigProperties.getProperty("native_full_screen_debug"))
//            buildConfigField("String", "native_full_screen_2f", adsConfigProperties.getProperty("native_full_screen_2f_debug"))
//            buildConfigField("String", "banner_all", adsConfigProperties.getProperty("banner_all_debug"))
//            buildConfigField("String", "native_language_2_1", adsConfigProperties.getProperty("native_language_1_1_debug"))
//            buildConfigField("String", "native_language_2_2", adsConfigProperties.getProperty("native_language_1_2_debug"))
//            buildConfigField("String", "native_onboarding_2_1", adsConfigProperties.getProperty("native_onboarding1_1_debug"))
//            buildConfigField("String", "native_onboarding_2_2", adsConfigProperties.getProperty("native_onboarding1_2_debug"))
//            buildConfigField("String", "native_full_screen_2_1", adsConfigProperties.getProperty("native_full_screen_debug"))
//            buildConfigField("String", "native_full_screen_2f_2", adsConfigProperties.getProperty("native_full_screen_2f_debug"))
//            buildConfigField("String", "native_feature_2", adsConfigProperties.getProperty("native_feature_debug"))
//
//            buildConfigField("Boolean", "build_debug", "true")
//        }
//
//        create("appProduct") {
//            manifestPlaceholders["ad_app_id"] = "ca-app-pub-7121787699260095~7434168279"
//
//            buildConfigField("String", "inter_splash", adsConfigProperties.getProperty("inter_splash"))
//            buildConfigField("String", "inter_splash_2f", adsConfigProperties.getProperty("inter_splash_2f"))
//            buildConfigField("String", "native_language_1_1", adsConfigProperties.getProperty("native_language_1_1"))
//            buildConfigField("String", "native_language_1_2", adsConfigProperties.getProperty("native_language_1_2"))
//            buildConfigField("String", "native_onboarding1_1", adsConfigProperties.getProperty("native_onboarding1_1"))
//            buildConfigField("String", "native_onboarding1_2", adsConfigProperties.getProperty("native_onboarding1_2"))
//            buildConfigField("String", "appopen_resume", adsConfigProperties.getProperty("appopen_resume"))
//            buildConfigField("String", "inter_home", adsConfigProperties.getProperty("inter_home"))
//            buildConfigField("String", "native_feature", adsConfigProperties.getProperty("native_feature"))
//            buildConfigField("String", "banner_splash", adsConfigProperties.getProperty("banner_splash"))
//            buildConfigField("String", "native_full_screen", adsConfigProperties.getProperty("native_full_screen"))
//            buildConfigField("String", "native_full_screen_2f", adsConfigProperties.getProperty("native_full_screen_2f"))
//            buildConfigField("String", "banner_all", adsConfigProperties.getProperty("banner_all"))
//            buildConfigField("String", "native_language_2_1", adsConfigProperties.getProperty("native_language_2_1"))
//            buildConfigField("String", "native_language_2_2", adsConfigProperties.getProperty("native_language_2_2"))
//            buildConfigField("String", "native_onboarding_2_1", adsConfigProperties.getProperty("native_onboarding_2_1"))
//            buildConfigField("String", "native_onboarding_2_2", adsConfigProperties.getProperty("native_onboarding_2_2"))
//            buildConfigField("String", "native_full_screen_2_1", adsConfigProperties.getProperty("native_full_screen_2_1"))
//            buildConfigField("String", "native_full_screen_2f_2", adsConfigProperties.getProperty("Native_full_screen_2f_2"))
//            buildConfigField("String", "native_feature_2", adsConfigProperties.getProperty("native_feature_2"))
//
//            buildConfigField("Boolean", "build_debug", "false")
//        }
//    }




dependencies {
//    implementation(project(mapOf("path" to ":ads")))
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.activity:activity:1.10.1")
    implementation("com.google.firebase:firebase-config-ktx:22.1.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")

    implementation("com.google.firebase:firebase-analytics:22.4.0")
    implementation("com.google.firebase:firebase-config:22.1.0")
    implementation("com.google.firebase:firebase-crashlytics:19.4.2")
    implementation("androidx.legacy:legacy-support-v4:1.0.0")
    implementation("androidx.fragment:fragment-ktx:1.5.6")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.preference:preference-ktx:1.2.1")

    // hilt
    implementation("com.google.dagger:hilt-android:2.55")
    kapt("com.google.dagger:hilt-compiler:2.55")

    // rxkotlin
    implementation("io.reactivex.rxjava3:rxandroid:3.0.2")
    implementation("io.reactivex.rxjava3:rxkotlin:3.0.1")

    //Recycler view
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    //Gson
    implementation("com.google.code.gson:gson:2.11.0")

    // Room Database
    val room_version = "2.7.0"
    implementation("androidx.room:room-runtime:$room_version")
    annotationProcessor("androidx.room:room-compiler:$room_version")
    kapt("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:$room_version")


    //shimmer
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    //AdMob
//    implementation("com.google.android.gms:play-services-ads:22.4.0")

    //Firebase
//    implementation("com.google.firebase:firebase-config-ktx:21.5.0")
//    implementation(platform("com.google.firebase:firebase-bom:32.2.3"))
//    implementation("com.google.firebase:firebase-crashlytics-ktx")
//    implementation("com.google.firebase:firebase-analytics-ktx")

    // ViewModel and LiveData
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-common-java8:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")

//    navigation
    val nav_version = "2.8.9"
    implementation("androidx.navigation:navigation-fragment-ktx:$nav_version")
    implementation("androidx.navigation:navigation-ui-ktx:$nav_version")

    //dot indicator
    implementation("com.tbuonomo:dotsindicator:5.0")

    // Permission Helper
    implementation("com.github.fondesa:kpermissions-coroutines:3.5.0")

    //Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    // Permission Helper
    implementation("com.github.fondesa:kpermissions-coroutines:3.5.0")

    //UCrop
    implementation("com.github.yalantis:ucrop:2.2.8")

    implementation ("com.google.android.material:material:1.12.0")

    //pick Colour
    implementation("com.github.yukuku:ambilwarna:2.0.1")

    //Exo player for smoother video
    implementation ("com.google.android.exoplayer:exoplayer:2.19.1")
    implementation ("com.google.android.exoplayer:exoplayer-ui:2.19.1")

    //mobile ads
//    implementation("com.google.android.gms:play-services-ads:24.2.0")
//    implementation("com.google.ads.mediation:pangle:6.5.0.8.0") //Pangle
//    implementation("com.google.ads.mediation:mintegral:16.9.61.0")

//    implementation ("com.arthenica:ffmpeg-kit-full:6.0")

    //smooth bottom bar
    implementation ("com.github.ibrahimsn98:SmoothBottomBar:1.7.9")

    //skeleton load
    implementation ("com.faltenreich:skeletonlayout:5.0.0")
}

// Allow references to generated code
kapt {
    correctErrorTypes = true
}}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.10.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("com.google.firebase:firebase-analytics:22.4.0")
    implementation("com.google.firebase:firebase-crashlytics:19.4.3")
}
