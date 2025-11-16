
/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : MANTIENE LOS ITEMS ESPECIFICOS QUE CONFORMAN LA ORDEN QUE SE CREO ( TIPO, CANTIDAD, PRECIO)


*/package Orden;

public class OrdenDetalle {
    private Integer id;
    private Integer idOrden;
    private String tipo;    // SERVICIO | REPUESTO
    private Integer idItem; // id servicio o id repuesto
    private Integer cantidad;
    private Double precio;

    public OrdenDetalle(){}
    public OrdenDetalle(Integer id,Integer idOrden,String tipo,Integer idItem,Integer cantidad,Double precio){
        this.id=id; this.idOrden=idOrden; this.tipo=tipo; this.idItem=idItem; this.cantidad=cantidad; this.precio=precio;
    }

    public Integer getId(){ return id; } public void setId(Integer v){ id=v; }
    public Integer getIdOrden(){ return idOrden; } public void setIdOrden(Integer v){ idOrden=v; }
    public String getTipo(){ return tipo; } public void setTipo(String v){ tipo=v; }
    public Integer getIdItem(){ return idItem; } public void setIdItem(Integer v){ idItem=v; }
    public Integer getCantidad(){ return cantidad; } public void setCantidad(Integer v){ cantidad=v; }
    public Double getPrecio(){ return precio; } public void setPrecio(Double v){ precio=v; }
}
