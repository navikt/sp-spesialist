package no.nav.helse.spesialist.application

import no.nav.helse.bootstrap.EnvironmentToggles

class TestEnvironmentToggles(
    override val kanBeslutteEgneSaker: Boolean = false,
    override val kanGodkjenneUtenBesluttertilgang: Boolean = false,
    override val devGcp: Boolean = false,
    @Volatile override var brukHarFullmaktBehov: Boolean = false,
) : EnvironmentToggles
