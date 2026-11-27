package Dominio;

import java.util.ArrayList;
import java.util.List;

public class Controladora {

    private static List<Proveedor> aListaProveedores = new ArrayList<>();
    private static List<Producto> aListaProductos = new ArrayList<>();
    private static List<Stock> aListaStocks = new ArrayList<>();
    private static List<Pedido> aListaPedidos = new ArrayList<>();

    // Raíz "virtual" del árbol. Las categorías raíz (Electrónica, Ropa, Hogar)
    // cuelgan de ella. Se le pone nivel -1 para que sus hijos queden en nivel 0
    // y así las rutas quedan como breadcrumbs: Inicio > Electrónica > Celulares
    private static Categoria raiz = crearRaiz();

    private static Categoria crearRaiz(){
        Categoria inicio = new Categoria(0, "Inicio", "Raíz del catálogo");
        inicio.setNivel(-1);
        return inicio;
    }

    //#region Categorías
    public Categoria getRaiz(){
        return raiz;
    }

    // Muestra el árbol completo (pre-orden) con nivel y cantidad de productos
    public void MostrarArbol(){
        System.out.println("🏠 " + raiz.getNombre() + " [ID: " + raiz.getId() + "]");
        for (Categoria unaCat : raiz.getSubcategorias()) {
            unaCat.mostrarArbol(1);
        }
    }

    // DFS desde la raíz
    public Categoria BuscarCategoria(int pId){
        return raiz.buscarPorId(pId);
    }

    public List<Categoria> BuscarCategoriasPorNombre(String pNombre){
        return raiz.buscarPorNombre(pNombre);
    }

    // pIdPadre = 0 para crear una categoría raíz
    public boolean AgregarCategoria(Categoria pCategoria, int pIdPadre){
        Categoria CategoriaABuscar = this.BuscarCategoria(pCategoria.getId());
        Categoria CategoriaPadre = this.BuscarCategoria(pIdPadre);
        if(CategoriaABuscar == null && CategoriaPadre != null){
            CategoriaPadre.agregarSubcategoria(pCategoria);
            return true;
        }
        return false;
    }

    public boolean ModificarCategoria(int pId, String pNombre, String pDescripcion){
        Categoria CategoriaAModificar = this.BuscarCategoria(pId);
        if(CategoriaAModificar != null && CategoriaAModificar != raiz){
            CategoriaAModificar.setNombre(pNombre);
            CategoriaAModificar.setDescripcion(pDescripcion);
            return true;
        }
        return false;
    }

    // Solo se elimina si no tiene subcategorías ni productos en ningún nivel inferior
    public boolean EliminarCategoria(int pId){
        Categoria CategoriaAEliminar = this.BuscarCategoria(pId);
        if(CategoriaAEliminar != null && CategoriaAEliminar != raiz && CategoriaAEliminar.puedeSerEliminada()){
            return CategoriaAEliminar.getCategoriaPadre().eliminarSubcategoria(pId);
        }
        return false;
    }

    // Mueve una categoría a otro padre. Los niveles se recalculan solos
    // (setNivel es recursivo). No se permite moverla dentro de sí misma
    // o de un descendiente suyo porque se generaría un ciclo.
    public boolean MoverCategoria(int pId, int pIdNuevoPadre){
        Categoria CategoriaAMover = this.BuscarCategoria(pId);
        Categoria NuevoPadre = this.BuscarCategoria(pIdNuevoPadre);
        if(CategoriaAMover == null || NuevoPadre == null || CategoriaAMover == raiz){
            return false;
        }
        if(NuevoPadre.existeCiclo(CategoriaAMover)){
            return false;
        }
        CategoriaAMover.moverA(NuevoPadre);
        return true;
    }

    // Reporte de inventario por rama (recursivo)
    public double ValorInventarioPorRama(int pIdCategoria){
        Categoria unaCategoria = this.BuscarCategoria(pIdCategoria);
        if(unaCategoria == null){
            return 0;
        }
        return unaCategoria.calcularValorInventario(aListaStocks);
    }
    //#endregion Categorías

    //#region Proveedores
    public List<Proveedor> ListaProveedores(){
        return aListaProveedores;
    }

    public Proveedor BuscarProveedor(int pId){
        for (Proveedor unaCat: aListaProveedores) {
            if(unaCat.getId() == pId){
                return unaCat;
            }
        }
        return null;
    }

    public boolean AgregarProveedor(Proveedor pProveedor){
        Proveedor ProveedorABuscar = this.BuscarProveedor(pProveedor.getId());
        if(ProveedorABuscar == null){
            aListaProveedores.add(pProveedor);
            return true;
        }
        return false;
    }

    public boolean ModificarProveedor(int pId, String pNombre, String pContacto,
                                      String pTelefono, String pEmail, String pDireccion){
        Proveedor ProveedorAModificar = this.BuscarProveedor(pId);
        if(ProveedorAModificar != null){
            ProveedorAModificar.setNombre(pNombre);
            ProveedorAModificar.setContacto(pContacto);
            ProveedorAModificar.setTelefono(pTelefono);
            ProveedorAModificar.setEmail(pEmail);
            ProveedorAModificar.setDireccion(pDireccion);
            return true;
        }
        return false;
    }

    // No se puede eliminar un proveedor que suministra productos o tiene pedidos
    public boolean EliminarProveedor(int pId){
        Proveedor ProveedorAEliminar = this.BuscarProveedor(pId);
        if(ProveedorAEliminar != null && ProveedorAEliminar.contarProductos() == 0
                && this.PedidosPorProveedor(pId).isEmpty()){
            aListaProveedores.remove(ProveedorAEliminar);
            return true;
        }
        return false;
    }
    //#endregion Proveedores

    //#region Productos
    public List<Producto> ListaProductos(){
        return aListaProductos;
    }

    public Producto BuscarProducto(int pId){
        for (Producto unProd: aListaProductos) {
            if(unProd.getId() == pId){
                return unProd;
            }
        }
        return null;
    }

    // Agrega el producto y lo vincula con su categoría (nodo del árbol) y su proveedor
    public boolean AgregarProducto(Producto pProducto){
        Producto ProductoABuscar = this.BuscarProducto(pProducto.getId());
        if(ProductoABuscar == null && pProducto.getCategoria() != null && pProducto.getProveedor() != null
                && pProducto.getCategoria() != raiz){
            aListaProductos.add(pProducto);
            pProducto.getCategoria().agregarProducto(pProducto);
            pProducto.getProveedor().agregarProducto(pProducto);
            return true;
        }
        return false;
    }

    public boolean ModificarProducto(int pId, String pNombre, String pDescripcion, double pPrecio,
                                     int pIdCategoria, int pIdProveedor, boolean pActivo){
        Producto ProductoAModificar = this.BuscarProducto(pId);
        Categoria unaCategoria = this.BuscarCategoria(pIdCategoria);
        Proveedor unProveedor = this.BuscarProveedor(pIdProveedor);
        if(ProductoAModificar != null && unaCategoria != null && unaCategoria != raiz && unProveedor != null){
            ProductoAModificar.setNombre(pNombre);
            ProductoAModificar.setDescripcion(pDescripcion);
            ProductoAModificar.setPrecio(pPrecio);
            ProductoAModificar.setActivo(pActivo);
            if(ProductoAModificar.getCategoria() != unaCategoria){
                ProductoAModificar.cambiarCategoria(unaCategoria);
            }
            if(ProductoAModificar.getProveedor() != unProveedor){
                ProductoAModificar.cambiarProveedor(unProveedor);
            }
            return true;
        }
        return false;
    }

    // Borra el producto, lo desvincula de categoría/proveedor y elimina su stock asociado
    public boolean EliminarProducto(int pId){
        Producto ProductoAEliminar = this.BuscarProducto(pId);
        if(ProductoAEliminar != null){
            ProductoAEliminar.getCategoria().quitarProducto(ProductoAEliminar);
            ProductoAEliminar.getProveedor().quitarProducto(ProductoAEliminar);
            Stock unStock = this.BuscarStockPorProducto(pId);
            if(unStock != null){
                aListaStocks.remove(unStock);
            }
            aListaProductos.remove(ProductoAEliminar);
            return true;
        }
        return false;
    }

    // Productos de una categoría y TODAS sus subcategorías (recursivo)
    public List<Producto> ProductosPorCategoria(int pIdCategoria){
        Categoria unaCategoria = this.BuscarCategoria(pIdCategoria);
        if(unaCategoria == null){
            return new ArrayList<>();
        }
        return unaCategoria.getProductosRecursivo();
    }

    public List<Producto> ProductosPorProveedor(int pIdProveedor){
        Proveedor unProveedor = this.BuscarProveedor(pIdProveedor);
        if(unProveedor == null){
            return new ArrayList<>();
        }
        return unProveedor.getProductos();
    }

    public List<Producto> ProductosConStockBajo(){
        List<Producto> resultado = new ArrayList<>();
        for (Stock unStock : aListaStocks) {
            if(unStock.verificarStockBajo()){
                resultado.add(unStock.getProducto());
            }
        }
        return resultado;
    }
    //#endregion Productos

    //#region Stock
    public List<Stock> ListaStocks(){
        return aListaStocks;
    }

    public Stock BuscarStock(int pId){
        for (Stock unStock: aListaStocks) {
            if(unStock.getId() == pId){
                return unStock;
            }
        }
        return null;
    }

    public Stock BuscarStockPorProducto(int pIdProducto){
        for (Stock unStock: aListaStocks) {
            if(unStock.getProducto().getId() == pIdProducto){
                return unStock;
            }
        }
        return null;
    }

    public int ProximoIdStock(){
        int max = 0;
        for (Stock unStock: aListaStocks) {
            if(unStock.getId() > max){
                max = unStock.getId();
            }
        }
        return max + 1;
    }

    // Un solo registro de stock por producto
    public boolean AgregarStock(Stock pStock){
        if(this.BuscarStock(pStock.getId()) == null
                && this.BuscarStockPorProducto(pStock.getProducto().getId()) == null){
            aListaStocks.add(pStock);
            return true;
        }
        return false;
    }

    public boolean ModificarStock(int pId, String pUbicacion, int pStockMinimo){
        Stock StockAModificar = this.BuscarStock(pId);
        if(StockAModificar != null){
            StockAModificar.setUbicacion(pUbicacion);
            StockAModificar.setStockMinimo(pStockMinimo);
            return true;
        }
        return false;
    }

    public boolean EliminarStock(int pId){
        Stock StockAEliminar = this.BuscarStock(pId);
        if(StockAEliminar != null){
            aListaStocks.remove(StockAEliminar);
            return true;
        }
        return false;
    }

    public boolean IngresarUnidades(int pIdStock, int pCantidad){
        Stock unStock = this.BuscarStock(pIdStock);
        return unStock != null && unStock.agregarStock(pCantidad);
    }

    public boolean DescontarUnidades(int pIdStock, int pCantidad){
        Stock unStock = this.BuscarStock(pIdStock);
        return unStock != null && unStock.descontarStock(pCantidad);
    }

    public double ValorTotalInventario(){
        double total = 0;
        for (Stock unStock : aListaStocks) {
            total += unStock.calcularValorTotal();
        }
        return total;
    }

    // Filtra el stock usando el árbol: stock de los productos de la rama
    public List<Stock> StocksPorCategoria(int pIdCategoria){
        List<Stock> resultado = new ArrayList<>();
        for (Producto unProducto : this.ProductosPorCategoria(pIdCategoria)) {
            Stock unStock = this.BuscarStockPorProducto(unProducto.getId());
            if(unStock != null){
                resultado.add(unStock);
            }
        }
        return resultado;
    }
    //#endregion Stock

    //#region Pedidos
    public List<Pedido> ListaPedidos(){
        return aListaPedidos;
    }

    public Pedido BuscarPedido(int pId){
        for (Pedido unPedido: aListaPedidos) {
            if(unPedido.getId() == pId){
                return unPedido;
            }
        }
        return null;
    }

    public List<Pedido> PedidosPorProveedor(int pIdProveedor){
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido unPedido : aListaPedidos) {
            if(unPedido.getProveedor().getId() == pIdProveedor){
                resultado.add(unPedido);
            }
        }
        return resultado;
    }

    public boolean AgregarPedido(Pedido pPedido){
        Pedido PedidoABuscar = this.BuscarPedido(pPedido.getId());
        if(PedidoABuscar == null && pPedido.getProveedor() != null){
            aListaPedidos.add(pPedido);
            return true;
        }
        return false;
    }

    // Solo se puede pedir al proveedor productos que él suministra
    public boolean AgregarDetallePedido(int pIdPedido, int pIdProducto, int pCantidad, double pPrecioUnitario){
        Pedido unPedido = this.BuscarPedido(pIdPedido);
        Producto unProducto = this.BuscarProducto(pIdProducto);
        if(unPedido != null && unProducto != null
                && unProducto.getProveedor().getId() == unPedido.getProveedor().getId()){
            return unPedido.agregarDetalle(unProducto, pCantidad, pPrecioUnitario);
        }
        return false;
    }

    public boolean EliminarDetallePedido(int pIdPedido, int pIdDetalle){
        Pedido unPedido = this.BuscarPedido(pIdPedido);
        return unPedido != null && unPedido.eliminarDetalle(pIdDetalle);
    }

    // Cambia el estado. Si pasa a "recibido" se actualiza el stock automáticamente.
    public boolean CambiarEstadoPedido(int pId, String pNuevoEstado){
        Pedido unPedido = this.BuscarPedido(pId);
        if(unPedido == null || !unPedido.cambiarEstado(pNuevoEstado)){
            return false;
        }
        if(pNuevoEstado.equals(Pedido.RECIBIDO)){
            for (DetallePedido unDetalle : unPedido.getDetalles()) {
                Stock unStock = this.BuscarStockPorProducto(unDetalle.getProducto().getId());
                if(unStock == null){
                    // si el producto aún no tenía stock, se le crea uno
                    unStock = new Stock(this.ProximoIdStock(), unDetalle.getProducto(), 0, "Sin asignar", 0);
                    aListaStocks.add(unStock);
                }
                unStock.agregarStock(unDetalle.getCantidad());
            }
        }
        return true;
    }

    // Un pedido recibido no se elimina (ya impactó en el stock)
    public boolean EliminarPedido(int pId){
        Pedido PedidoAEliminar = this.BuscarPedido(pId);
        if(PedidoAEliminar != null && !PedidoAEliminar.getEstado().equals(Pedido.RECIBIDO)){
            aListaPedidos.remove(PedidoAEliminar);
            return true;
        }
        return false;
    }
    //#endregion Pedidos

    //#region Cargo datos
    public static void CargoDatos(){
        Controladora unaControladora = new Controladora();

        // ----- Proveedores -----
        Proveedor unProveedor = new Proveedor(1,"Manix", "Elma Nicero", "1234", "manix@mani.com", "Manices 2314, Colonia");
        Proveedor otroProveedor = new Proveedor(2,"El Trigal", "Galle Tita", "4567", "galle@eltrigal.com", "Galletin 123, J.Lacaze");
        Proveedor otroMaProveedor = new Proveedor(3,"Pepsico", "Coca Cola", "9874", "pepsi@coca.com", "Sprite 678, Rosario");
        aListaProveedores.add(unProveedor);
        aListaProveedores.add(otroProveedor);
        aListaProveedores.add(otroMaProveedor);

        // ----- Árbol de categorías -----
        Categoria electronica = new Categoria(1, "Electrónica", "Productos electrónicos");
        Categoria celulares = new Categoria(2, "Celulares", "Smartphones y accesorios");
        Categoria computadoras = new Categoria(3, "Computadoras", "PCs y portátiles");
        Categoria laptops = new Categoria(4, "Laptops", "Computadoras portátiles");
        Categoria desktop = new Categoria(5, "Desktop", "PCs de escritorio");
        Categoria audio = new Categoria(6, "Audio", "Auriculares y parlantes");
        Categoria ropa = new Categoria(7, "Ropa", "Indumentaria");
        Categoria hombre = new Categoria(8, "Hombre", "Ropa de hombre");
        Categoria mujer = new Categoria(9, "Mujer", "Ropa de mujer");
        Categoria hogar = new Categoria(10, "Hogar", "Artículos para el hogar");
        Categoria cocina = new Categoria(11, "Cocina", "Utensilios de cocina");
        Categoria decoracion = new Categoria(12, "Decoración", "Objetos decorativos");

        raiz.agregarSubcategoria(electronica);
        electronica.agregarSubcategoria(celulares);
        electronica.agregarSubcategoria(computadoras);
        computadoras.agregarSubcategoria(laptops);
        computadoras.agregarSubcategoria(desktop);
        electronica.agregarSubcategoria(audio);
        raiz.agregarSubcategoria(ropa);
        ropa.agregarSubcategoria(hombre);
        ropa.agregarSubcategoria(mujer);
        raiz.agregarSubcategoria(hogar);
        hogar.agregarSubcategoria(cocina);
        hogar.agregarSubcategoria(decoracion);

        // ----- Productos (se vinculan a categoría y proveedor) -----
        unaControladora.AgregarProducto(new Producto(1, "Samsung Galaxy A55", "Celular 128GB", 18000, celulares, unProveedor));
        unaControladora.AgregarProducto(new Producto(2, "iPhone 15", "Celular 256GB", 45000, celulares, unProveedor));
        unaControladora.AgregarProducto(new Producto(3, "Lenovo IdeaPad 3", "Laptop 15.6\" 16GB RAM", 32000, laptops, unProveedor));
        unaControladora.AgregarProducto(new Producto(4, "MacBook Air M3", "Laptop 13\"", 60000, laptops, unProveedor));
        unaControladora.AgregarProducto(new Producto(5, "PC Gamer Ryzen 7", "Desktop con RTX 4060", 55000, desktop, unProveedor));
        unaControladora.AgregarProducto(new Producto(6, "Auriculares JBL Tune", "Bluetooth", 3500, audio, otroMaProveedor));
        unaControladora.AgregarProducto(new Producto(7, "Camisa Oxford", "Camisa de algodón", 1800, hombre, otroProveedor));
        unaControladora.AgregarProducto(new Producto(8, "Vestido Floral", "Vestido de verano", 2400, mujer, otroProveedor));
        unaControladora.AgregarProducto(new Producto(9, "Juego de Sartenes", "Set de 3 antiadherentes", 4200, cocina, otroMaProveedor));
        unaControladora.AgregarProducto(new Producto(10, "Lámpara de Pie", "Lámpara LED moderna", 3900, decoracion, otroMaProveedor));
        unaControladora.AgregarProducto(new Producto(11, "Cargador USB-C", "Cargador rápido 25W", 900, electronica, unProveedor));

        // ----- Stock para cada producto -----
        unaControladora.AgregarStock(new Stock(1, unaControladora.BuscarProducto(1), 15, "Depósito A - Estante 1", 5));
        unaControladora.AgregarStock(new Stock(2, unaControladora.BuscarProducto(2), 3, "Depósito A - Estante 1", 5));
        unaControladora.AgregarStock(new Stock(3, unaControladora.BuscarProducto(3), 8, "Depósito A - Estante 2", 3));
        unaControladora.AgregarStock(new Stock(4, unaControladora.BuscarProducto(4), 2, "Depósito A - Estante 2", 3));
        unaControladora.AgregarStock(new Stock(5, unaControladora.BuscarProducto(5), 4, "Depósito A - Estante 3", 2));
        unaControladora.AgregarStock(new Stock(6, unaControladora.BuscarProducto(6), 25, "Depósito B - Estante 1", 10));
        unaControladora.AgregarStock(new Stock(7, unaControladora.BuscarProducto(7), 40, "Depósito C - Estante 1", 15));
        unaControladora.AgregarStock(new Stock(8, unaControladora.BuscarProducto(8), 12, "Depósito C - Estante 2", 15));
        unaControladora.AgregarStock(new Stock(9, unaControladora.BuscarProducto(9), 10, "Depósito B - Estante 2", 4));
        unaControladora.AgregarStock(new Stock(10, unaControladora.BuscarProducto(10), 6, "Depósito B - Estante 3", 2));
        unaControladora.AgregarStock(new Stock(11, unaControladora.BuscarProducto(11), 50, "Depósito A - Estante 4", 20));

        // ----- Pedidos -----
        // Pedido 1: pendiente
        Pedido unPedido = new Pedido(1, unProveedor);
        unaControladora.AgregarPedido(unPedido);
        unaControladora.AgregarDetallePedido(1, 2, 10, 38000);
        unaControladora.AgregarDetallePedido(1, 4, 5, 52000);

        // Pedido 2: recibido (se carga ya recibido; su stock se considera incluido en el inicial)
        Pedido otroPedido = new Pedido(2, otroProveedor);
        unaControladora.AgregarPedido(otroPedido);
        unaControladora.AgregarDetallePedido(2, 7, 20, 1200);
        unaControladora.AgregarDetallePedido(2, 8, 10, 1600);
        otroPedido.cambiarEstado(Pedido.RECIBIDO);
    }
    //#endregion
}
