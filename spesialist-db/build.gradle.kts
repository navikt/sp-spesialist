plugins {
    id("no.nav.sykepenger.gradle-plugins.kotlin")
    `java-test-fixtures`
}

dependencies {
    api(project(":db-migrations"))
    api(project(":spesialist-application"))

    implementation(libs.kotliquery)
    implementation(libs.hikari)
    implementation(libs.postgresJdbcDriver)

    implementation(libs.bundles.jackson)
    implementation(libs.micrometer.prometheus)

    testFixturesImplementation(libs.testcontainers.postgres)

    testImplementation(testFixtures(project(":spesialist-application")))
    testImplementation(testFixtures(project(":spesialist-domain")))
    testImplementation(libs.bundles.flyway.postgres)
}
