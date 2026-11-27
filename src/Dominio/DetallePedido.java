package Dominio;

// Clase auxiliar: un ítem (renglón) de un Pedido
public class DetallePedido {
    private int aId;
    private Pedido aPedido;
    private Producto aProducto;
    private int aCantidad;
    private double aPrecioUnitario;

    public int getId() {
        return aId;
    }
    public void setId(int pId) {
        this.aId = pId;
    }

    public Pedido getPedido() {
        return aPedido;
    }
    public void setPedido(Pedido pPedido) {
        this.aPedido = pPedido;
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
    }

    public double getPrecioUnitario() {
        return aPrecioUnitario;
    }
    public void setPrecioUnitario(double pPrecioUnitario) {
        this.aPrecioUnitario = pPrecioUnitario;
    }

    public DetallePedido(int pId, Pedido pPedido, Producto pProducto, int pCantidad, double pPrecioUnitario){
        this.aId = pId;
        this.aPedido = pPedido;
        this.aProducto = pProducto;
        this.aCantidad = pCantidad;
        this.aPrecioUnitario = pPrecioUnitario;
    }

    // cantidad × precio unitario
    public double getSubtotal(){
        return this.aCantidad * this.aPrecioUnitario;
    }

    public @Override String toString(){
        return "   " + this.getId() + " - " + this.getProducto().getNombre() +
                " x " + this.getCantidad() + " a $" + String.format("%.2f", this.getPrecioUnitario()) +
                " = $" + String.format("%.2f", this.getSubtotal());
    }
}
