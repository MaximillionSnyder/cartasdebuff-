package com.maximillionsnyder.cartasdebuff.domain

import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

/* Búsqueda tolerante compartida por Skills, Personajes y Apoyos. Es lógica pura
   (sin dependencias de Android) para poder probarla con JUnit, y se ejecuta en
   cada pulsación del buscador, así que la normalización de los textos del
   catálogo se cachea.

   La idea:
   - Se normaliza todo a minúsculas, sin tildes ni signos, y los espacios y
     signos quedan como separadores. «Pokémon» y «pokemon» son lo mismo;
     «T.M. Opera O» queda como «t m opera o» y su forma compacta «tmoperao».
   - La consulta se parte en tokens y todos deben aparecer en el mismo texto
     (un nombre o un título), en cualquier orden. Cada token puede ser una
     palabra exacta, el principio de una palabra, una subcadena del texto sin
     espacios (nombres compactos, japonés/coreano/chino) o una errata pequeña.
   - Las consultas de 1 o 2 letras no toleran erratas: o aparecen literalmente
     o no coinciden, para que no se conviertan en un comodín.
   - El puntaje es mayor cuanto mejor es la coincidencia (frase idéntica o
     prefijo, palabra exacta, prefijo de palabra, subcadena y, por último,
     errata). Con él se ordena la lista y el orden habitual de cada pantalla
     actúa como desempate. */

private const val MAXIMO_CACHE = 12000

/* Texto ya normalizado y troceado. Guardar los tokens evita rehacer el trabajo
   en cada pulsación. */
private data class TextoNormalizado(
    val normalizado: String,
    val tokens: List<String>,
    val compacto: String,
)

/* Consulta ya normalizada. `compacto` es la unión de los tokens sin espacios. */
private data class ConsultaNormalizada(
    val tokens: List<String>,
    val compacto: String,
) {
    val esUnToken: Boolean get() = tokens.size == 1
}

/* Caché acotada y sin dependencias de Android: los textos del catálogo son
   siempre los mismos, así que a partir de la primera búsqueda se reutilizan.
   Si algún día crece demasiado (por ejemplo por consultas distintas), se vacía
   y se vuelve a llenar; es más barato que crecer sin control. */
private val cacheNormalizados = ConcurrentHashMap<String, TextoNormalizado>()

private fun normalizar(texto: String): TextoNormalizado {
    cacheNormalizados[texto]?.let { return it }
    val normalizado = plegar(texto)
    val tokens = if (normalizado.isEmpty()) emptyList() else normalizado.split(' ')
    val resultado = TextoNormalizado(
        normalizado = normalizado,
        tokens = tokens,
        compacto = tokens.joinToString(""),
    )
    if (cacheNormalizados.size >= MAXIMO_CACHE) cacheNormalizados.clear()
    cacheNormalizados[texto] = resultado
    return resultado
}

private fun plegar(texto: String): String {
    /* NFKD separa las tildes de su letra (y también descompone compatibilidades
       como las letras de ancho completo). Lo que no sea letra o dígito se
       convierte en un único separador. */
    val descompuesto = Normalizer.normalize(texto, Normalizer.Form.NFKD)
    val salida = StringBuilder(descompuesto.length)
    var separadorPendiente = false
    for (caracter in descompuesto) {
        /* Las marcas combinantes (tildes, diéresis, dakuten...) desaparecen sin
           separar la palabra: «Pokémon» queda «pokemon» y no «poke mon». */
        val tipo = Character.getType(caracter)
        if (tipo == Character.NON_SPACING_MARK.toInt() ||
            tipo == Character.COMBINING_SPACING_MARK.toInt() ||
            tipo == Character.ENCLOSING_MARK.toInt()) {
            continue
        }
        val minuscula = Character.toLowerCase(caracter)
        if (Character.isLetterOrDigit(minuscula)) {
            if (separadorPendiente && salida.length > 0) salida.append(' ')
            salida.append(minuscula)
            separadorPendiente = false
        } else {
            separadorPendiente = true
        }
    }
    return salida.toString()
}

/* Normaliza un texto como lo hace la búsqueda: minúsculas, sin tildes ni
   signos y con los espacios colapsados. Útil para los tests y para depurar. */
fun normalizarBusqueda(texto: String): String = normalizar(texto).normalizado

/* Tokens (palabras ya normalizadas) de un texto. */
fun tokensBusqueda(texto: String): List<String> = normalizar(texto).tokens

/* Forma sin espacios de un texto normalizado. */
fun compactarBusqueda(texto: String): String = normalizar(texto).compacto

/* Distancia de Levenshtein entre dos cadenas (coste 1 por inserción, borrado o
   sustitución). La búsqueda real usa una versión acotada que no calcula de
   más; esta se queda para los tests y para casos puntuales. */
fun distanciaLevenshtein(a: String, b: String): Int {
    val tope = maxOf(a.length, b.length)
    return distanciaLevenshteinAcotada(a, b, tope)
}

/* Devuelve la distancia si es <= limite; si no, limite + 1. Solo recorre la
   banda de celdas que podrían estar dentro del límite, así que con umbrales
   pequeños cuesta O(longitud · límite) y no O(longitud²). */
private fun distanciaLevenshteinAcotada(a: String, b: String, limite: Int): Int {
    val tope = limite.coerceAtLeast(0)
    if (a == b) return 0
    if (Math.abs(a.length - b.length) > tope) return tope + 1
    var anterior = IntArray(b.length + 1) { if (it <= tope) it else tope + 1 }
    var actual = IntArray(b.length + 1) { tope + 1 }
    for (i in 1..a.length) {
        java.util.Arrays.fill(actual, tope + 1)
        actual[0] = if (i <= tope) i else tope + 1
        val desde = maxOf(1, i - tope)
        val hasta = minOf(b.length, i + tope)
        val ca = a[i - 1]
        for (j in desde..hasta) {
            val coste = if (ca == b[j - 1]) 0 else 1
            val valor = minOf(
                anterior[j] + 1,
                actual[j - 1] + 1,
                anterior[j - 1] + coste,
            )
            actual[j] = if (valor <= tope) valor else tope + 1
        }
        val intercambio = anterior
        anterior = actual
        actual = intercambio
    }
    val distancia = anterior[b.length]
    return if (distancia <= tope) distancia else tope + 1
}

/* Erratas admitidas según la longitud del token. Con 1 o 2 letras no se admite
   ninguna: si no aparece literalmente, no coincide. */
private fun umbralErratas(longitud: Int): Int = when {
    longitud <= 2 -> 0
    longitud <= 5 -> 1
    else -> 2
}

/* Puntúa cuánto se parece la consulta a un conjunto de textos (por ejemplo el
   nombre y el título de una carta en todos los idiomas). Devuelve null si no
   coincide con ninguno; cuanto mayor es el entero, mejor es la coincidencia.
   Una consulta en blanco puntúa 0 (coincide con todo). Si la consulta no tiene
   ninguna letra ni dígito no coincide con nada. */
fun puntajeBusqueda(consulta: String, textos: Iterable<String?>): Int? {
    if (consulta.isBlank()) return 0
    val normalizada = normalizar(consulta)
    if (normalizada.tokens.isEmpty()) return null
    val q = ConsultaNormalizada(normalizada.tokens, normalizada.compacto)
    var mejor: Int? = null
    for (texto in textos) {
        if (texto == null || texto.isBlank()) continue
        val campo = normalizar(texto)
        val puntaje = puntajeTexto(q, campo) ?: continue
        val anterior = mejor
        mejor = if (anterior == null || puntaje > anterior) puntaje else anterior
    }
    return mejor
}

private fun puntajeTexto(consulta: ConsultaNormalizada, campo: TextoNormalizado): Int? {
    if (campo.compacto.isEmpty()) return null
    var total = 0
    for (token in consulta.tokens) {
        val parcial = puntajeToken(token, consulta, campo) ?: return null
        total += parcial
    }
    /* Bonus por la frase entera: cubre tanto «Gold Ship» como «goldship» o un
       nombre japonés sin espacios. */
    if (campo.compacto == consulta.compacto) {
        total += 2000
    } else if (campo.compacto.startsWith(consulta.compacto)) {
        total += 600
    } else if (campo.compacto.contains(consulta.compacto)) {
        total += 300
    }
    return total
}

private fun puntajeToken(
    token: String,
    consulta: ConsultaNormalizada,
    campo: TextoNormalizado,
): Int? {
    if (campo.tokens.any { it == token }) return 100
    if (campo.tokens.any { it.startsWith(token) }) return 80
    if (campo.compacto.contains(token)) return 60
    val umbral = umbralErratas(token.length)
    if (umbral == 0) return null
    var mejorDistancia = umbral + 1
    for (palabra in campo.tokens) {
        if (Math.abs(palabra.length - token.length) > umbral) continue
        val distancia = distanciaLevenshteinAcotada(token, palabra, umbral)
        if (distancia < mejorDistancia) mejorDistancia = distancia
    }
    /* Si toda la consulta es un solo token se compara también contra el nombre
       compacto entero: así «golshp» encuentra «Gold Ship» y «tokaiteo» a
       «Tokai Teio», donde la errata cae en mitad de varias palabras. */
    if (consulta.esUnToken && Math.abs(campo.compacto.length - token.length) <= umbral) {
        val distancia = distanciaLevenshteinAcotada(token, campo.compacto, umbral)
        if (distancia < mejorDistancia) mejorDistancia = distancia
    }
    return if (mejorDistancia <= umbral) 40 - mejorDistancia * 10 else null
}

/* Ordena resultados ya puntuados de mayor a menor puntaje; a igual puntaje usa
   el comparador de la pantalla para conservar su orden habitual. */
fun <T> ordenarPorPuntaje(
    resultados: List<Pair<T, Int>>,
    desempate: Comparator<T>,
): List<T> {
    val comparador = Comparator<Pair<T, Int>> { a, b ->
        val porPuntaje = b.second.compareTo(a.second)
        if (porPuntaje != 0) porPuntaje else desempate.compare(a.first, b.first)
    }
    return resultados.sortedWith(comparador).map { it.first }
}
