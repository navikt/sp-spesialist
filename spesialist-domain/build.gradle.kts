plugins {
    id("no.nav.sykepenger.gradle-plugins.kotlin")
    `java-test-fixtures`
}

dependencies {
    implementation(libs.bundles.logback)

    testImplementation(libs.mockk)
}
