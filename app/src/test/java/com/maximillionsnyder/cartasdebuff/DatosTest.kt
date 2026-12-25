package com.maximillionsnyder.cartasdebuff

import com.maximillionsnyder.cartasdebuff.data.CharacterCardDto
import com.maximillionsnyder.cartasdebuff.data.ScenarioDto
import com.maximillionsnyder.cartasdebuff.data.SkillDto
import com.maximillionsnyder.cartasdebuff.data.SupportCardDto
import com.maximillionsnyder.cartasdebuff.data.jsonParser
import com.maximillionsnyder.cartasdebuff.data.toDomain
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_ACELERACION
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_ACELERACION_PROPIA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_FATIGA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_RUSHED
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VELOCIDAD
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VELOCIDAD_PROPIA
import com.maximillionsnyder.cartasdebuff.domain.DEBUFF_VISION
import com.maximillionsnyder.cartasdebuff.domain.texto
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DatosTest {

    private val skills: List<SkillDto> = jsonParser.decodeFromString(leer("data/skills.json"))
    private val personajes: Map<String, CharacterCardDto> = jsonParser.decodeFromString(leer("data/character-cards.json"))
    private val apoyos: Map<String, SupportCardDto> = jsonParser.decodeFromString(leer("data/support-cards.json"))
    private val escenarios: Map<String, ScenarioDto> = jsonParser.decodeFromString(leer("data/scenarios.json"))

    @Test
    fun conteos() {
        assertEquals(1921, skills.size)
        assertEquals(270, personajes.size)
        assertEquals(563, apoyos.size)
        assertEquals(14, escenarios.size)
    }

    @Test
    fun uniqueDeTokaiTeio() {
        val skill = skills.first { it.id == 110031 }
        assertEquals(1, skill.sources.characterCards.size)
        assertEquals(100302, skill.sources.characterCards[0].cardId)
        assertEquals(listOf("unique"), skill.sources.characterCards[0].kinds)
    }

    @Test
    fun totalesDeFuentes() {
        assertEquals(2825, skills.sumOf { it.sources.characterCards.size })
        assertEquals(1282, skills.sumOf { it.sources.characterEvents.size })
        assertEquals(1540, skills.sumOf { it.sources.supportEvents.size })
        assertEquals(4015, skills.sumOf { it.sources.supportHints.size })
        assertEquals(109, skills.sumOf { it.sources.scenarioEvents.size })
    }

    @Test
    fun referenciasResueltas() {
        val cartasSinMetadata = skills
            .flatMap { it.sources.characterCards.map { fuente -> fuente.cardId } + it.sources.characterEvents }
            .filterNot { personajes.containsKey(it.toString()) }
            .distinct()
        assertTrue("Cartas sin metadata: $cartasSinMetadata", cartasSinMetadata.isEmpty())

        val apoyosSinMetadata = skills
            .flatMap { it.sources.supportHints + it.sources.supportEvents }
            .filterNot { apoyos.containsKey(it.toString()) }
            .distinct()
        assertTrue("Apoyos sin metadata: $apoyosSinMetadata", apoyosSinMetadata.isEmpty())

        val escenariosSinMetadata = skills
            .flatMap { it.sources.scenarioEvents }
            .filterNot { escenarios.containsKey(it.toString()) }
            .distinct()
        assertTrue("Escenarios sin metadata: $escenariosSinMetadata", escenariosSinMetadata.isEmpty())
    }

    @Test
    fun efectosDeVelocidadYAceleracion() {
        val dominio = skills.map { it.toDomain() }
        assertEquals(1301, dominio.count { it.daVelocidad })
        assertEquals(389, dominio.count { it.daAceleracion })
    }

    @Test
    fun direccionDeVelocidadYAceleracion() {
        /* El chip padre de Velocidad/Aceleración deja pasar las dos direcciones;
           sus subtipos separan subir de bajar. 27 skills suben y bajan velocidad
           a la vez (por ejemplo, robar velocidad a un rival), así que la unión
           no es la suma. */
        val dominio = skills.map { it.toDomain() }
        assertEquals(54, dominio.count { it.bajaVelocidad })
        assertEquals(1328, dominio.count { it.daVelocidad || it.bajaVelocidad })
        assertEquals(9, dominio.count { it.bajaAceleracion })
        assertEquals(398, dominio.count { it.daAceleracion || it.bajaAceleracion })
    }

    @Test
    fun subtiposDeDebuff() {
        /* Los siete subtipos cubren las 79 skills con la etiqueta dbf sin dejar
           ninguna fuera. Dos skills (201021 y 201022) hacen a la vez fatiga y
           aceleración; los dos debuffs propios van en su subtipo aparte. */
        val dominio = skills.map { it.toDomain() }
        val debuffs = dominio.filter { "dbf" in it.types }
        assertEquals(79, debuffs.size)
        assertEquals(35, debuffs.count { DEBUFF_VELOCIDAD in it.tiposDebuff })
        assertEquals(29, debuffs.count { DEBUFF_FATIGA in it.tiposDebuff })
        assertEquals(6, debuffs.count { DEBUFF_ACELERACION in it.tiposDebuff })
        assertEquals(5, debuffs.count { DEBUFF_VISION in it.tiposDebuff })
        assertEquals(4, debuffs.count { DEBUFF_RUSHED in it.tiposDebuff })
        assertEquals(1, debuffs.count { DEBUFF_VELOCIDAD_PROPIA in it.tiposDebuff })
        assertEquals(1, debuffs.count { DEBUFF_ACELERACION_PROPIA in it.tiposDebuff })
        assertTrue(debuffs.all { it.tiposDebuff.isNotEmpty() })
        assertEquals(
            listOf(201021, 201022),
            debuffs
                .filter { DEBUFF_FATIGA in it.tiposDebuff && DEBUFF_ACELERACION in it.tiposDebuff }
                .map { it.id },
        )
        assertEquals(setOf(DEBUFF_VELOCIDAD_PROPIA), debuffs.first { it.id == 300151 }.tiposDebuff)
        assertEquals(setOf(DEBUFF_ACELERACION_PROPIA), debuffs.first { it.id == 300161 }.tiposDebuff)
    }

    @Test
    fun versionGenConTexto() {
        val dominio = skills.map { it.toDomain() }
        assertEquals(292, dominio.count { it.geneVersion != null })
        assertEquals(
            155,
            dominio.count { it.geneVersion?.let { gen -> gen.name.texto("en") != null || gen.desc.texto("en") != null } == true },
        )
    }

    @Test
    fun estrellasDeApoyosFiltrables() {
        /* Los chips de la pantalla de apoyos ofrecen 1★, 2★ y 3★: ninguna carta
           debe quedar fuera de esas tres opciones. */
        val rarities = apoyos.values.map { it.rarity }.distinct().sortedBy { it ?: 0 }
        assertEquals(listOf(1, 2, 3), rarities)
    }

    @Test
    fun tiposDeApoyosConocidos() {
        val tipos = apoyos.values.map { it.type ?: "?" }.distinct().sorted()
        assertEquals(
            listOf("friend", "group", "guts", "intelligence", "power", "speed", "stamina"),
            tipos,
        )
    }

    @Test
    fun apoyosConFechaDeLanzamientoEnGlobal() {
        /* La lista de apoyos avisa de si la carta ya salió en el servidor global:
           el dato trae la fecha (ISO) cuando sí, y nula mientras solo está en JP.
           Casi la mitad del catálogo sigue sin salir fuera de Japón. */
        val conGlobal = apoyos.values.filter { !it.releaseGlobal.isNullOrBlank() }
        val soloJp = apoyos.values.filter { it.releaseGlobal.isNullOrBlank() }
        assertEquals(279, conGlobal.size)
        assertEquals(284, soloJp.size)
        assertTrue(soloJp.all { !it.releaseJp.isNullOrBlank() })
        assertTrue(conGlobal.all { !it.releaseJp.isNullOrBlank() })
        val fechaIso = Regex("""\d{4}-\d{2}-\d{2}""")
        assertTrue(conGlobal.all { fechaIso.matches(it.releaseGlobal!!) })
        assertTrue(
            "Hay cartas con fecha global anterior a la de Japón",
            conGlobal.all { it.releaseGlobal!! >= it.releaseJp!! },
        )
        assertEquals("2025-06-26", apoyos.getValue("10001").releaseGlobal)
        assertEquals("2021-02-24", apoyos.getValue("10001").releaseJp)
        val conocida = apoyos.getValue("10001").toDomain()
        assertTrue(conocida.lanzadaEnGlobal("2025-06-26"))
        assertTrue(!conocida.lanzadaEnGlobal("2025-06-25"))
        val soloJpCarta = apoyos.getValue("30321").toDomain()
        assertTrue(!soloJpCarta.lanzadaEnGlobal("2999-12-31"))
    }

    @Test
    fun duracionesDeCondicionesEnMilesimasExactas() {
        /* En la app las duraciones se muestran en segundos: el dataset usa
           milisegundos exactos, así que no hace falta redondear. */
        val tiempos = skills.flatMap { it.conditions }.mapNotNull { it.baseTime }.filter { it > 0 }
        assertEquals(1958, tiempos.size)
        assertEquals(emptyList<Long>(), tiempos.filter { it % 1000L != 0L }.distinct())
    }

    private fun leer(ruta: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(ruta)) { "Falta $ruta en el classpath" }
            .bufferedReader().use { it.readText() }

    @Test
    fun lasSkillsQueSoloEstanEnJaponLlevanElAvisoSinEn() {
        /* 200014 (右回りの鬼 / Right-Handed Demon) no está en el servidor global
           aunque GameTora no lo marque: la lista a mano del volcado lo corrige. */
        assertEquals(listOf("en"), skills.first { it.id == 200014 }.unreleased)
        assertTrue("en" in skills.first { it.id == 200024 }.unreleased)
    }
}
