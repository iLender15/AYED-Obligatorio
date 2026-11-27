package Dominio;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {
    private int aId;
    private String aNombre;
    private String aContacto;
    private String aTelefono;
    private String aEmail;
    private String aDireccion;
    private List<Producto> aProductos;   // productos que suministra este proveedor

    public int getId() {
        return aId;
    }
    public void setId(int pId) {
        this.aId = pId;
    }

    public String getNombre() {
        return aNombre;
    }
    public void setNombre(String pNombre) {
        this.aNombre = pNombre;
    }

    public String getContacto() {
        return aContacto;
    }
    public void setContacto(String pContacto) {
        this.aContacto = pContacto;
    }

    public String getTelefono() {
        return aTelefono;
    }
    public void setTelefono(String pTelefono) {
        this.aTelefono = pTelefono;
    }

    public String getEmail() {
        return aEmail;
    }
    public void setEmail(String pEmail) {
        this.aEmail = pEmail;
    }

    public String getDireccion() {
        return aDireccion;
    }
    public void setDireccion(String pDireccion) {
        this.aDireccion = pDireccion;
    }

    public Proveedor(int pId, String pNombre, String pContacto, String pTelefono,
                     String pEmail, String pDireccion){
        this.aId = pId;
        this.aNombre = pNombre;
        this.aContacto = pContacto;
        this.aTelefono = pTelefono;
        this.aEmail = pEmail;
        this.aDireccion = pDireccion;
        this.aProductos = new ArrayList<>();
    }

    // Obtener todos los productos de este proveedor
    public List<Producto> getProductos() {
        return aProductos;
    }

    // Contar productos suministrados
    public int contarProductos() {
        return aProductos.size();
    }

    public void agregarProducto(Producto pProducto) {
        this.aProductos.add(pProducto);
    }

    public boolean quitarProducto(Producto pProducto) {
        for (Producto unProducto : aProductos) {
            if (unProducto.getId() == pProducto.getId()) {
                aProductos.remove(unProducto);
                return true;
            }
        }
        return false;
    }

    public @Override String toString(){
        return this.getId() + " - " + this.getNombre() + " " + this.getContacto() +
                " " + this.getTelefono() + " " + this.getEmail() + " " + this.getDireccion();
    }
}
