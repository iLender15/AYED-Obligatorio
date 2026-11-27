package Dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Pedido de reposición a un proveedor
public class Pedido {
    public static final String PENDIENTE = "pendiente";
    public static final String RECIBIDO = "recibido";
    public static final String CANCELADO = "cancelado";

    private int aId;
    private LocalDate aFechaPedido;
    private Proveedor aProveedor;
    private String aEstado;
    private List<DetallePedido> aDetalles;
    private double aTotal;
    private int aProximoIdDetalle;     // para numerar los detalles 1, 2, 3...

    public int getId() {
        return aId;
    }
    public void setId(int pId) {
        this.aId = pId;
    }

    public LocalDate getFechaPedido() {
        return aFechaPedido;
    }
    public void setFechaPedido(LocalDate pFechaPedido) {
        this.aFechaPedido = pFechaPedido;
    }

    public Proveedor getProveedor() {
        return aProveedor;
    }
    public void setProveedor(Proveedor pProveedor) {
        this.aProveedor = pProveedor;
    }

    public String getEstado() {
        return aEstado;
    }

    public List<DetallePedido> getDetalles() {
        return aDetalles;
    }

    public double getTotal() {
        return aTotal;
    }

    public Pedido(int pId, Proveedor pProveedor){
        this.aId = pId;
        this.aFechaPedido = LocalDate.now();
        this.aProveedor = pProveedor;
        this.aEstado = PENDIENTE;
        this.aDetalles = new ArrayList<>();
        this.aTotal = 0;
        this.aProximoIdDetalle = 1;
    }

    // Agregar un ítem (solo si el pedido sigue pendiente). Recalcula el total.
    public boolean agregarDetalle(Producto pProducto, int pCantidad, double pPrecioUnitario){
        if(!this.aEstado.equals(PENDIENTE) || pCantidad <= 0 || pPrecioUnitario < 0){
            return false;
        }
        DetallePedido unDetalle = new DetallePedido(aProximoIdDetalle, this, pProducto, pCantidad, pPrecioUnitario);
        aProximoIdDetalle++;
        this.aDetalles.add(unDetalle);
        this.calcularTotal();
        return true;
    }

    // Quitar un ítem por su ID. Recalcula el total.
    public boolean eliminarDetalle(int pIdDetalle){
        if(!this.aEstado.equals(PENDIENTE)){
            return false;
        }
        for (DetallePedido unDetalle : aDetalles) {
            if(unDetalle.getId() == pIdDetalle){
                aDetalles.remove(unDetalle);
                this.calcularTotal();
                return true;
            }
        }
        return false;
    }

    // Sumar todos los detalles
    public double calcularTotal(){
        double total = 0;
        for (DetallePedido unDetalle : aDetalles) {
            total += unDetalle.getSubtotal();
        }
        this.aTotal = total;
        return total;
    }

    // Modificar estado. Solo un pedido pendiente puede pasar a recibido o cancelado.
    public boolean cambiarEstado(String pNuevoEstado){
        if(!this.aEstado.equals(PENDIENTE)){
            return false;
        }
        if(pNuevoEstado.equals(RECIBIDO) || pNuevoEstado.equals(CANCELADO)){
            this.aEstado = pNuevoEstado;
            return true;
        }
        return false;
    }

    public @Override String toString(){
        String texto = "Pedido " + this.getId() + " | " + this.getFechaPedido() +
                " | Proveedor: " + this.getProveedor().getNombre() +
                " | Estado: " + this.getEstado().toUpperCase() +
                " | Total: $" + String.format("%.2f", this.getTotal());
        for (DetallePedido unDetalle : aDetalles) {
            texto += "\n" + unDetalle;
        }
        return texto;
    }
}
