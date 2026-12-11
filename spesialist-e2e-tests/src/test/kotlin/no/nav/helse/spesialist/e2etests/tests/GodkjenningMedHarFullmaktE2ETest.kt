package no.nav.helse.spesialist.e2etests.tests

import no.nav.helse.spesialist.e2etests.AbstractE2EIntegrationTest
import no.nav.helse.spesialist.e2etests.E2ETestApplikasjon
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Isolated

@Isolated("Togglen gjelder hele E2E-applikasjonen")
class GodkjenningMedHarFullmaktE2ETest : AbstractE2EIntegrationTest() {
    @BeforeEach
    fun skruPåHarFullmaktBehov() {
        E2ETestApplikasjon.environmentToggles.brukHarFullmaktBehov = true
    }

    @AfterEach
    fun skruAvHarFullmaktBehov() {
        E2ETestApplikasjon.environmentToggles.brukHarFullmaktBehov = false
    }

    @Test
    fun `sender HarFullmakt-behov og godkjenner når personen har fullmakt`() {
        harFullmaktBehovLøser.harFullmakt = true

        søknadOgGodkjenningbehovKommerInn()

        assertBehovSendt("HarFullmakt")
        assertBehovIkkeSendt("Fullmakt")
        assertHarFullmakt(true)
        assertGodkjenningsbehovBesvart(godkjent = true, automatiskBehandlet = true)
    }

    @Test
    fun `sender HarFullmakt-behov og godkjenner når personen ikke har fullmakt`() {
        harFullmaktBehovLøser.harFullmakt = false

        søknadOgGodkjenningbehovKommerInn()

        assertBehovSendt("HarFullmakt")
        assertBehovIkkeSendt("Fullmakt")
        assertHarFullmakt(false)
        assertGodkjenningsbehovBesvart(godkjent = true, automatiskBehandlet = true)
    }
}
