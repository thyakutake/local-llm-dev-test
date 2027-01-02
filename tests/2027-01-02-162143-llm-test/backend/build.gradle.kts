plugins {
    application
    kotlin("jvm") version "2.1.21"
}
repositories { mavenCentral() }
dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.19.1")
    testImplementation(kotlin("test"))
}
application { mainClass.set("register.ServerKt") }
tasks.test { useJUnitPlatform() }
