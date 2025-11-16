/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : MODELA LOS DATOS DE LOS VEHICULOS QUE NECESITAMOS INGRESAR, TAMBIEN LO RELACIONA CON EL CLIENTE.


*/
package Vehiculo;

public class Vehiculo {
    private Integer id;
    private Integer idCliente;
    private String placa;
    private String marca;
    private String modelo;
    private Integer anio;

    public Vehiculo(){}
    public Vehiculo(Integer id, Integer idCliente, String placa, String marca, String modelo, Integer anio) {
        this.id=id; this.idCliente=idCliente; this.placa=placa; this.marca=marca; this.modelo=modelo; this.anio=anio;
    }

    public Integer getId(){ return id; }                 public void setId(Integer v){ id=v; }
    public Integer getIdCliente(){ return idCliente; }   public void setIdCliente(Integer v){ idCliente=v; }
    public String getPlaca(){ return placa; }            public void setPlaca(String v){ placa=v; }
    public String getMarca(){ return marca; }            public void setMarca(String v){ marca=v; }
    public String getModelo(){ return modelo; }          public void setModelo(String v){ modelo=v; }
    public Integer getAnio(){ return anio; }             public void setAnio(Integer v){ anio=v; }

    @Override public String toString(){ return placa + " | " + (marca!=null?marca:"") + " " + (modelo!=null?modelo:""); }
}

