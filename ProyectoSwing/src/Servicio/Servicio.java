/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : Sirve para ingresar los servicios utilizados en las ordenes de trabajo


*/
package Servicio;

public class Servicio {
    private Integer id;
    private String nombre;
    private Double precio;
    private Boolean esManoObra;

    public Servicio(){}
    public Servicio(Integer id, String nombre, Double precio){
        this.id=id; this.nombre=nombre; this.precio=precio; this.esManoObra=false;
    }
    public Servicio(Integer id, String nombre, Double precio, Boolean esManoObra){
        this.id=id; this.nombre=nombre; this.precio=precio; this.esManoObra=esManoObra;
    }

    public Integer getId(){ return id; }      public void setId(Integer v){ id=v; }
    public String getNombre(){ return nombre; } public void setNombre(String v){ nombre=v; }
    public Double getPrecio(){ return precio; } public void setPrecio(Double v){ precio=v; }
    public Boolean getEsManoObra() { return esManoObra; } public void setEsManoObra(Boolean v){ esManoObra=v; }

    @Override public String toString(){
        String suf = (esManoObra!=null && esManoObra)? " [MO]":"";
        return nombre + " (Q" + String.format("%.2f",precio) + ")" + suf;
    }
}
