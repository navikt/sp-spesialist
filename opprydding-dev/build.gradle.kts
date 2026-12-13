plugins {
    id("no.nav.sykepenger.gradle-plugins.deployable")
}

sykepengerDeployable {
    mainClass = "no.nav.helse.opprydding.AppKt"
}

dependencies {
    implementation(libs.postgresSocketFactory)
    implementation(libs.rapidsAndRivers)
    implementation(libs.bundles.jackson)
    implementation(libs.postgresJdbcDriver)
    implementation(libs.kotliquery)
    implementation(libs.hikari)
    implementation(libs.bundles.logback)

    testImplementation(project(":db-migrations"))

    testImplementation(libs.rapidsAndRiversTest)

    testImplementation(testFixtures(project(":spesialist-db")))
}
