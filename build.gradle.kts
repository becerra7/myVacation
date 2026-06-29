// Root build — plugins declared here (apply false) so modules can apply them and
// the Android Gradle Plugin is on the classpath for the conditional Android target.
plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.androidApplication) apply false
}
