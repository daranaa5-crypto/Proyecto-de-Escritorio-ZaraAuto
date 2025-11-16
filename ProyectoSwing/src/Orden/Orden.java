/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : CONTIENE LOS DATOS RELACIONADOS AL TRABAJO REALIZADO


*/
package Orden;

import java.sql.Timestamp;

public class Orden {
    private Integer id;
    private Timestamp fecha;
    private Integer idVehiculo;
    private String observaciones;
    private String estado;

    public Orden() {}

    // Constructor completo 
    public Orden(Integer id, Timestamp fecha, Integer idVehiculo, String observaciones, String estado) {
        this.id = id;
        this.fecha = fecha;
        this.idVehiculo = idVehiculo;
        this.observaciones = observaciones;
        this.estado = estado;
    }

    // Constructor usado al crear una nueva orden 
    public Orden(Integer idVehiculo, String observaciones) {
        this.idVehiculo = idVehiculo;
        this.observaciones = observaciones;
    }

  
    public Orden(Integer id, Integer idVehiculo, String observaciones, String estado) {
        this.id = id;
        this.idVehiculo = idVehiculo;
        this.observaciones = observaciones;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public Integer getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(Integer idVehiculo) { this.idVehiculo = idVehiculo; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
