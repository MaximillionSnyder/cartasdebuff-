package com.maximillionsnyder.cartasdebuff.domain

/* Ids de los subtipos de debuff: los guarda el filtro y los comparten la
   pantalla y los tests. No cambian con el idioma; el texto sale de
   TX_PANTALLAS. */
const val DEBUFF_VELOCIDAD = "velocidad"
const val DEBUFF_FATIGA = "fatiga"
const val DEBUFF_ACELERACION = "aceleracion"
const val DEBUFF_VISION = "vision"
const val DEBUFF_RUSHED = "rushed"
const val DEBUFF_VELOCIDAD_PROPIA = "velocidad_propia"
const val DEBUFF_ACELERACION_PROPIA = "aceleracion_propia"

val TIPOS_DEBUFF = listOf(
    DEBUFF_VELOCIDAD,
    DEBUFF_FATIGA,
    DEBUFF_ACELERACION,
    DEBUFF_VISION,
    DEBUFF_RUSHED,
    DEBUFF_VELOCIDAD_PROPIA,
    DEBUFF_ACELERACION_PROPIA,
)

/* Direcciones de los subtipos de Velocidad y Aceleración. */
const val EFECTO_SUBIR = "subir"
const val EFECTO_BAJAR = "bajar"

val SENTIDOS_EFECTO = listOf(EFECTO_SUBIR, EFECTO_BAJAR)

/* Filtros de la lista de skills, sin dependencias de Android para poder
   probarlos con JUnit. Los subtipos de un chip solo cuentan cuando el chip
   padre está encendido; si no hay ningún subtipo marcado, el chip padre deja
   pasar todo lo que toca (los debuffs si es Debuff, las dos direcciones si es
   Velocidad o Aceleración). Con varios subtipos marcados se une con OR. */
data class FiltroSkills(
    val rareza: String = "todas",
    val soloDebuff: Boolean = false,
    val tiposDebuff: List<String> = emptyList(),
    val soloVelocidad: Boolean = false,
    val tiposVelocidad: List<String> = emptyList(),
    val soloAceleracion: Boolean = false,
    val tiposAceleracion: List<String> = emptyList(),
    val ocultarSinEn: Boolean = false,
    val fuentes: List<String> = emptyList(),
) {
    /* Chips puestos, como los cuenta la pastilla del panel. Los subtipos suman
       igual que cualquier otro chip; Favoritas y Orden no cuentan, como antes. */
    val activos: Int
        get() = (if (rareza != "todas") 1 else 0) +
            (if (soloDebuff) 1 else 0) +
            tiposDebuff.size +
            (if (soloVelocidad) 1 else 0) +
            tiposVelocidad.size +
            (if (soloAceleracion) 1 else 0) +
            tiposAceleracion.size +
            (if (ocultarSinEn) 1 else 0) +
            fuentes.size
}

private fun coincideSentido(tipos: List<String>, sube: Boolean, baja: Boolean): Boolean {
    if (tipos.isEmpty()) return sube || baja
    return tipos.any { tipo ->
        (tipo == EFECTO_SUBIR && sube) || (tipo == EFECTO_BAJAR && baja)
    }
}

fun coincideFiltros(skill: Skill, filtro: FiltroSkills): Boolean {
    val coincideRareza = when (filtro.rareza) {
        "normal" -> skill.rarity == 1
        "rara" -> skill.rarity == 2
        "unica" -> skill.rarity == 3 || skill.rarity == 5
        "evolucion" -> skill.rarity == 4 || skill.rarity == 6
        else -> true
    }
    val coincideDebuff = !filtro.soloDebuff || (
        "dbf" in skill.types &&
            (filtro.tiposDebuff.isEmpty() || filtro.tiposDebuff.any { it in skill.tiposDebuff })
        )
    val coincideVelocidad = !filtro.soloVelocidad ||
        coincideSentido(filtro.tiposVelocidad, skill.daVelocidad, skill.bajaVelocidad)
    val coincideAceleracion = !filtro.soloAceleracion ||
        coincideSentido(filtro.tiposAceleracion, skill.daAceleracion, skill.bajaAceleracion)
    val coincideLanzamiento = !filtro.ocultarSinEn || "en" !in skill.unreleased
    val coincideFuente = filtro.fuentes.isEmpty() || filtro.fuentes.any { fuente ->
        when (fuente) {
            "char" -> skill.sources.characterCards.isNotEmpty()
            "char_e" -> skill.sources.characterEvents.isNotEmpty()
            "sup_hint" -> skill.sources.supportHints.isNotEmpty()
            "sup_e" -> skill.sources.supportEvents.isNotEmpty()
            "sce_e" -> skill.sources.scenarioEvents.isNotEmpty()
            else -> true
        }
    }
    return coincideRareza && coincideDebuff && coincideVelocidad &&
        coincideAceleracion && coincideLanzamiento && coincideFuente
}

fun filtrarSkills(skills: List<Skill>, filtro: FiltroSkills): List<Skill> =
    skills.filter { coincideFiltros(it, filtro) }
