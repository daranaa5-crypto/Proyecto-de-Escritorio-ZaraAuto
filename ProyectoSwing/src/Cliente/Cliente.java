/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : SE ENCARGA DE CREAR EL MODELO DEL CLIENTE DENTRO DEL SISTEMA, DEFINE ATRIBUTOS Y LOS METODOS GETTERS Y SETTERS 


*/
package Cliente;

public class Cliente {
    private Integer id;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String nit;

   
    public Cliente(){}

    public Cliente(Integer id, String nombre, String telefono, String email, String direccion, String nit) {
        this.id = id; this.nombre = nombre; this.telefono = telefono; this.email = email; this.direccion = direccion; this.nit = nit;
    }

    public Integer getId() { return id; }
    public void setId(Integer id){ this.id=id; }
    public String getNombre() { return nombre; }
    public void setNombre(String v){ this.nombre=v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v){ this.telefono=v; }
    public String getEmail() { return email; }
    public void setEmail(String v){ this.email=v; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String v){ this.direccion=v; }
    public String getNit() { return nit; }
    public void setNit(String v){ this.nit=v; }

    @Override public String toString(){ return nombre + (nit!=null && !nit.isEmpty()? " ("+nit+")":""); }
}
