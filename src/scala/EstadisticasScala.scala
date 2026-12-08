package Proyecto_Poo_juego.scala

import Proyecto_Poo_juego.Puntaje
import java.util.{List => JList}
import scala.jdk.CollectionConverters._

/**
 * Modulo funcional en Scala (interoperabilidad JVM con Java).
 * Calcula metricas estadisticas y clasificaciones sobre el ranking de Java.
 */
object EstadisticasScala {

  case class ResumenJugador(nombre: String, partidas: Int, mejorPuntaje: Int, promedio: Double)

  def calcularResumen(puntajesJava: JList[Puntaje]): JList[ResumenJugador] = {
    val lista = puntajesJava.asScala.toList
    lista
      .groupBy(_.nombre())
      .map { case (nombre, registros) =>
        val valores = registros.map(_.puntos())
        val prom = if (valores.isEmpty) 0.0 else valores.sum.toDouble / valores.size
        ResumenJugador(nombre, registros.size, valores.max, prom)
      }
      .toList
      .sortBy(-_.mejorPuntaje)
      .asJava
  }

  def porcentajeVictoriasAltas(puntajesJava: JList[Puntaje], umbral: Int): Double = {
    val lista = puntajesJava.asScala.toList
    if (lista.isEmpty) 0.0
    else (lista.count(_.puntos() >= umbral).toDouble / lista.size) * 100.0
  }
}
