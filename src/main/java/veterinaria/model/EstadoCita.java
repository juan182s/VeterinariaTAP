package veterinaria.model;

/**
 * Ciclo de una cita:
 * PROGRAMADA -> ATENDIENDO -> COMPLETADA
 * (o CANCELADA en cualquier momento antes de completarse).
 */
public enum EstadoCita {
    /** Cita agendada, todavia no se atiende. */
    PROGRAMADA,
    /** El veterinario esta atendiendo la cita. */
    ATENDIENDO,
    /** Cita terminada. */
    COMPLETADA,
    /** Cita cancelada. */
    CANCELADA
}
