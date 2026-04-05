plugins {
    application
}


group = "com.bertgarretsen"
version = "1.0.0"



repositories {
    mavenLocal()
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}


dependencies {
    implementation(libs.rsyntax)
    implementation(libs.flatlaf)
    implementation(libs.fernflower)
}


application {
    mainClass.set("com.bertgarretsen.guiflower.Application")
}