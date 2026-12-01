package veterinaria.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modelo (MVC) de la tabla cita: una cita entre una mascota y un veterinario.
 */
public class Cita {

    /** Id de la cita. */
    private int idCita;
    /** Id de la mascota. */
    private int idMascota;
    /** Id del veterinario. */
    private int idVeterinario;
    /** Fecha. */
    private LocalDate fecha;
    /** Hora. */
    private LocalTime hora;
    /** Motivo de la consulta. */
    private String motivo;
    /** Funcion para mostrar mensajes en la barra de estado. */
    private EstadoCita estado;

    /** Campos de apoyo para mostrar en la tabla (no se guardan). */
    private String mascotaNombre;
    /** Nombre del veterinario. */
    private String veterinarioNombre;

    /**
     * Crea un objeto cita vacio.
     */
    public Cita() {
    }

    /**
     * Crea un objeto cita con sus datos.
     *
     * @param idMascota id de la mascota
     * @param idVeterinario id del veterinario
     * @param fecha fecha
     * @param hora hora
     * @param motivo motivo de la consulta
     * @param estado estado de la cita
     */
    public Cita(int idMascota, int idVeterinario, LocalDate fecha, LocalTime hora,
                String motivo, EstadoCita estado) {
        this.idMascota = idMascota;
        this.idVeterinario = idVeterinario;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    /**
     * Crea un objeto cita con sus datos.
     *
     * @param idCita id de la cita
     * @param idMascota id de la mascota
     * @param idVeterinario id del veterinario
     * @param fecha fecha
     * @param hora hora
     * @param motivo motivo de la consulta
     * @param estado estado de la cita
     */
    public Cita(int idCita, int idMascota, int idVeterinario, LocalDate fecha, LocalTime hora,
                String motivo, EstadoCita estado) {
        this.idCita = idCita;
        this.idMascota = idMascota;
        this.idVeterinario = idVeterinario;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    /**
     * Devuelve id cita.
     *
     * @return id cita
     */
    public int getIdCita() {
        return idCita;
    }

    /**
     * Asigna id cita.
     *
     * @param idCita id de la cita
     */
    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    /**
     * Devuelve id mascota.
     *
     * @return id mascota
     */
    public int getIdMascota() {
        return idMascota;
    }

    /**
     * Asigna id mascota.
     *
     * @param idMascota id de la mascota
     */
    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    /**
     * Devuelve id veterinario.
     *
     * @return id veterinario
     */
    public int getIdVeterinario() {
        return idVeterinario;
    }

    /**
     * Asigna id veterinario.
     *
     * @param idVeterinario id del veterinario
     */
    public void setIdVeterinario(int idVeterinario) {
        this.idVeterinario = idVeterinario;
    }

    /**
     * Devuelve fecha.
     *
     * @return fecha
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Asigna fecha.
     *
     * @param fecha fecha
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Devuelve hora.
     *
     * @return hora
     */
    public LocalTime getHora() {
        return hora;
    }

    /**
     * Asigna hora.
     *
     * @param hora hora
     */
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    /**
     * Devuelve motivo.
     *
     * @return motivo
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Asigna motivo.
     *
     * @param motivo motivo de la consulta
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Devuelve estado.
     *
     * @return estado
     */
    public EstadoCita getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     *
     * @param estado estado de la cita
     */
    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    /**
     * Devuelve mascota nombre.
     *
     * @return mascota nombre
     */
    public String getMascotaNombre() {
        return mascotaNombre;
    }

    /**
     * Asigna mascota nombre.
     *
     * @param mascotaNombre nombre de la mascota
     */
    public void setMascotaNombre(String mascotaNombre) {
        this.mascotaNombre = mascotaNombre;
    }

    /**
     * Devuelve veterinario nombre.
     *
     * @return veterinario nombre
     */
    public String getVeterinarioNombre() {
        return veterinarioNombre;
    }

    /**
     * Asigna veterinario nombre.
     *
     * @param veterinarioNombre nombre del veterinario
     */
    public void setVeterinarioNombre(String veterinarioNombre) {
        this.veterinarioNombre = veterinarioNombre;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return fecha + " " + hora + " - " + mascotaNombre;
    }
}
