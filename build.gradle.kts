plugins {
    application
}


group = "com.bertgarretsen"
version = "1.0.0"
val mainClassName = "com.bertgarretsen.guiflower.Application"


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
    mainClass.set(mainClassName)
}

val jpackageInputDir = layout.buildDirectory.dir("jpackage-input")

val copyDependencies = tasks.register<Copy>("copyDependencies") {
    from(configurations.runtimeClasspath)
    into(jpackageInputDir)
}

val copyMainJar = tasks.register<Copy>("copyMainJar") {
    dependsOn("jar")
    from(tasks.named("jar"))
    into(jpackageInputDir)
}

tasks.register<Exec>("jpackage") {
    dependsOn(copyDependencies, copyMainJar)

    val mainJar = tasks.named<Jar>("jar").get().archiveFileName.get()
    val outputDir = layout.buildDirectory.dir("jpackage").get().asFile
    
    doFirst {
        outputDir.deleteRecursively()
        outputDir.mkdirs()
    }

    commandLine(
        "jpackage",
        "--type", "app-image",
        "--dest", outputDir.absolutePath,
        "--name", project.name,
        "--main-jar", mainJar,
        "--main-class", mainClassName,
        "--input", jpackageInputDir.get().asFile.absolutePath
    )
}