/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : NOS SIRVE PARA AGREGAR PRODUCTOS , REPUESTOS Y PIEZAS PARA AGREGAR A UNA ORDEN DE SERVICIO


*/
package Repuesto;

public class Repuesto {
    private Integer id;
    private String nombre;
    private Double precio;

    public Repuesto(){}
    public Repuesto(Integer id,String nombre,Double precio){ this.id=id; this.nombre=nombre; this.precio=precio; }

    public Integer getId(){ return id; } public void setId(Integer v){ id=v; }
    public String getNombre(){ return nombre; } public void setNombre(String v){ nombre=v; }
    public Double getPrecio(){ return precio; } public void setPrecio(Double v){ precio=v; }

    @Override public String toString(){ return nombre+" (Q"+String.format("%.2f",precio)+")"; }
}
