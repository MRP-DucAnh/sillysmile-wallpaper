pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        //ucrop
        maven { url = uri("https://jitpack.io")}

//        maven {
//            url = uri("https://dl-maven-android.mintegral.com/repository/mbridge_android_sdk_oversea")
//        }
//        maven {
//            url = uri("https://artifact.bytedance.com/repository/pangle/")
//        }
//        maven {
//            url = uri("https://android-sdk.is.com/")
//        }
    }
}

rootProject.name = "Silly Smile"
include(":app")
//include(":ads")
 