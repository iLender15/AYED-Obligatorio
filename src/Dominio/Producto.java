package Dominio;

import java.time.LocalDate;

public class Producto {
    private int aId;
    private String aNombre;
    private String aDescripcion;
    private double aPrecio;
    private Categoria aCategoria;      // nodo del árbol al que pertenece
    private Proveedor aProveedor;      // proveedor que lo suministra
    private LocalDate aFechaRegistro;
    private boolean aActivo;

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

    public String getDescripcion() {
        return aDescripcion;
    }
    public void setDescripcion(String pDescripcion) {
        this.aDescripcion = pDescripcion;
    }

    public double getPrecio() {
        return aPrecio;
    }
    public void setPrecio(double pPrecio) {
        this.aPrecio = pPrecio;
    }

    public Categoria getCategoria() {
        return aCategoria;
    }

    public Proveedor getProveedor() {
        return aProveedor;
    }

    public LocalDate getFechaRegistro() {
        return aFechaRegistro;
    }
    public void setFechaRegistro(LocalDate pFechaRegistro) {
        this.aFechaRegistro = pFechaRegistro;
    }

    public boolean isActivo() {
        return aActivo;
    }
    public void setActivo(boolean pActivo) {
        this.aActivo = pActivo;
    }

    public Producto(int pId, String pNombre, String pDescripcion, double pPrecio,
                    Categoria pCategoria, Proveedor pProveedor){
        this.aId = pId;
        this.aNombre = pNombre;
        this.aDescripcion = pDescripcion;
        this.aPrecio = pPrecio;
        this.aCategoria = pCategoria;
        this.aProveedor = pProveedor;
        this.aFechaRegistro = LocalDate.now();
        this.aActivo = true;
    }

    // Reasignar a otra categoría: se saca del nodo viejo y se cuelga del nuevo
    public void cambiarCategoria(Categoria pNuevaCategoria){
        if(this.aCategoria != null){
            this.aCategoria.quitarProducto(this);
        }
        pNuevaCategoria.agregarProducto(this);
        this.aCategoria = pNuevaCategoria;
    }

    // Reasignar a otro proveedor (mantiene actualizada la lista del proveedor)
    public void cambiarProveedor(Proveedor pNuevoProveedor){
        if(this.aProveedor != null){
            this.aProveedor.quitarProducto(this);
        }
        pNuevoProveedor.agregarProducto(this);
        this.aProveedor = pNuevoProveedor;
    }

    // Calcula el precio con descuento (no modifica el precio original)
    public double aplicarDescuento(double pPorcentaje){
        return this.aPrecio - (this.aPrecio * pPorcentaje / 100);
    }

    public @Override String toString(){
        return this.getId() + " - " + this.getNombre() + " (" + this.getDescripcion() + ")" +
                " $" + String.format("%.2f", this.getPrecio()) +
                " | Categoría: " + (aCategoria != null ? aCategoria.getRutaCompleta() : "-") +
                " | Proveedor: " + (aProveedor != null ? aProveedor.getNombre() : "-") +
                " | Alta: " + this.getFechaRegistro() +
                " | " + (this.isActivo() ? "Activo" : "Inactivo");
    }
}
