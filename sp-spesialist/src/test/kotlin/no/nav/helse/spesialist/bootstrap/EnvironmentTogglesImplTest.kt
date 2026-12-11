package no.nav.helse.spesialist.bootstrap

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EnvironmentTogglesImplTest {
    @Test
    fun `brukHarFullmaktBehov er på når BRUK_HAR_FULLMAKT_BEHOV finnes`() {
        assertTrue(EnvironmentTogglesImpl(mapOf("BRUK_HAR_FULLMAKT_BEHOV" to "true")).brukHarFullmaktBehov)
    }

    @Test
    fun `brukHarFullmaktBehov er av når BRUK_HAR_FULLMAKT_BEHOV mangler`() {
        assertFalse(EnvironmentTogglesImpl(emptyMap()).brukHarFullmaktBehov)
    }
}
