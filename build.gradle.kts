plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

/**
 * 强制 kotlin-stdlib 版本与编译器一致。
 *
 * 问题：某些依赖（kotlinx-serialization、coroutines）会传递引入
 * 更高版本的 kotlin-stdlib，导致 "incompatible metadata version" 错误。
 *
 * 解决：把所有 kotlin-* 构件强制到 libs.versions.toml 里的 kotlin 版本。
 */
subprojects {
    configurations.all {
        resolutionStrategy {
            val kotlinVersion = rootProject.libs.versions.kotlin.get()
            force(
                "org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion",
                "org.jetbrains.kotlin:kotlin-stdlib-jdk7:$kotlinVersion",
                "org.jetbrains.kotlin:kotlin-stdlib-jdk8:$kotlinVersion",
                "org.jetbrains.kotlin:kotlin-reflect:$kotlinVersion",
            )
        }
    }
}
