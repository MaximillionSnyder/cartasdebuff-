package com.maximillionsnyder.cartasdebuff.ui.cards

import com.maximillionsnyder.cartasdebuff.domain.CartaApoyo
import com.maximillionsnyder.cartasdebuff.domain.Skill
import com.maximillionsnyder.cartasdebuff.domain.ordenarPorPuntaje
import com.maximillionsnyder.cartasdebuff.domain.puntajeBusqueda

/* Filtros y orden de la pantalla de cartas de apoyo, sin dependencias de Android
   para poder cubrirlos con los tests unitarios. */
data class FiltroApoyos(
    val consulta: String = "",
    val tipo: String = "todos",
    val estrellas: Int = 0,
    val descendente: Boolean = false,
    /* Las cartas de gacha son la mayoría (464 de 563): poder esconderlas deja a
       la vista las de evento, promoción y tienda, que son las escasas. */
    val sinGacha: Boolean = false,
    /* Casi la mitad de las cartas (284 de 563) todavía no ha salido en el
       servidor global; esconderlas deja solo las que ya se pueden conseguir. */
    val soloGlobal: Boolean = false,
)

/* Orden por estrellas (1★→3★ o 3★→1★); el desempate por ID siempre es ascendente
   para que la lista sea estable al alternar la dirección. */
fun ordenApoyos(descendente: Boolean): Comparator<CartaApoyo> {
    val porRareza = if (descendente) {
        compareByDescending<CartaApoyo> { it.rarity ?: 0 }
    } else {
        compareBy<CartaApoyo> { it.rarity ?: 0 }
    }
    return porRareza.thenBy { it.supportId }
}

fun filtrarApoyos(cartas: List<CartaApoyo>, filtro: FiltroApoyos): List<CartaApoyo> {
    val consulta = filtro.consulta.trim()
    val orden = ordenApoyos(filtro.descendente)
    val filtradas = cartas.filter { carta ->
        val coincideTipo = filtro.tipo == "todos" || carta.type == filtro.tipo
        val coincideGacha = !filtro.sinGacha || carta.obtained != "gacha"
        val coincideEstrellas = filtro.estrellas == 0 || carta.rarity == filtro.estrellas
        val coincideGlobal = !filtro.soloGlobal || carta.lanzadaEnGlobal()
        coincideTipo && coincideEstrellas && coincideGacha && coincideGlobal
    }
    if (consulta.isBlank()) return filtradas.sortedWith(orden)

    /* Con texto de búsqueda manda la relevancia; a igualdad, el orden de
       siempre (estrellas y, luego, id). */
    val conPuntaje = filtradas.mapNotNull { carta ->
        val puntaje = puntajeBusqueda(consulta, carta.name.values + carta.title.values)
            ?: return@mapNotNull null
        carta to puntaje
    }
    return ordenarPorPuntaje(conPuntaje, orden)
}

/* Base de la agrupación desde Skills: se queda con las cartas de apoyo que dan
   al menos una de las habilidades elegidas. `skillsPorApoyo` ya reúne las que
   se obtienen por hint y por evento; un conjunto vacío no filtra (es el modo
   normal de Support) y el orden original de las cartas se conserva. */
fun apoyosQueDanAlgunaHabilidad(
    cartas: List<CartaApoyo>,
    habilidadesPorApoyo: Map<Int, List<Skill>>,
    habilidades: Set<Int>,
): List<CartaApoyo> {
    if (habilidades.isEmpty()) return cartas
    return cartas.filter { carta ->
        habilidadesPorApoyo[carta.supportId].orEmpty().any { it.id in habilidades }
    }
}
