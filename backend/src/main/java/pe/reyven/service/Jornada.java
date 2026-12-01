package pe.reyven.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * REY-VEN atiende de 6:00 p. m. a 2:00 a. m.: una jornada cruza la medianoche.
 * Se considera que la jornada D va desde D 06:00 hasta D+1 06:00.
 */
public final class Jornada {
    private static final int CORTE_HORAS = 6;

    private Jornada() { }

    public static LocalDate de(LocalDateTime momento) {
        return momento.minusHours(CORTE_HORAS).toLocalDate();
    }

    public static LocalDateTime inicio(LocalDate jornada) { return jornada.atTime(CORTE_HORAS, 0); }

    public static LocalDateTime fin(LocalDate jornada) { return inicio(jornada).plusDays(1); }
}
