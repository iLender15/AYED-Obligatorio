package Dominio;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Stock {
    private int aId;
    private Producto aProducto;
    private int aCantidad;
    private String aUbicacion;
    private LocalDateTime aFechaUltimaActualizacion;
    private int aStockMinimo;

    public int getId() {
        return aId;
    }
    public void setId(int pId) {
        this.aId = pId;
    }

    public Producto getProducto() {
        return aProducto;
    }
    public void setProducto(Producto pProducto) {
        this.aProducto = pProducto;
    }

    public int getCantidad() {
        return aCantidad;
    }
    public void setCantidad(int pCantidad) {
        this.aCantidad = pCantidad;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
    }

    public String getUbicacion() {
        return aUbicacion;
    }
    public void setUbicacion(String pUbicacion) {
        this.aUbicacion = pUbicacion;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
    }

    public LocalDateTime getFechaUltimaActualizacion() {
        return aFechaUltimaActualizacion;
    }

    public int getStockMinimo() {
        return aStockMinimo;
    }
    public void setStockMinimo(int pStockMinimo) {
        this.aStockMinimo = pStockMinimo;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
    }

    public Stock(int pId, Producto pProducto, int pCantidad, String pUbicacion, int pStockMinimo){
        this.aId = pId;
        this.aProducto = pProducto;
        this.aCantidad = pCantidad;
        this.aUbicacion = pUbicacion;
        this.aStockMinimo = pStockMinimo;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
    }

    // Incrementar inventario
    public boolean agregarStock(int pCantidad){
        if(pCantidad <= 0){
            return false;
        }
        this.aCantidad += pCantidad;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
        return true;
    }

    // Reducir inventario (no permite quedar en negativo)
    public boolean descontarStock(int pCantidad){
        if(pCantidad <= 0 || pCantidad > this.aCantidad){
            return false;
        }
        this.aCantidad -= pCantidad;
        this.aFechaUltimaActualizacion = LocalDateTime.now();
        return true;
    }

    // ¿Está bajo el mínimo?
    public boolean verificarStockBajo(){
        return this.aCantidad < this.aStockMinimo;
    }

    // cantidad × precio del producto
    public double calcularValorTotal(){
        return this.aCantidad * this.aProducto.getPrecio();
    }

    public @Override String toString(){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return this.getId() + " - " + this.getProducto().getNombre() +
                " | Cant: " + this.getCantidad() + " (mín. " + this.getStockMinimo() + ")" +
                " | Ubicación: " + this.getUbicacion() +
                " | Valor: $" + String.format("%.2f", this.calcularValorTotal()) +
                " | Act.: " + this.getFechaUltimaActualizacion().format(formato) +
                (this.verificarStockBajo() ? "  ⚠ STOCK BAJO" : "");
    }
}
