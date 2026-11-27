import Dominio.*;
import java.util.*;

public class Principal {

    public static void main(String[] args) {
        String opcion = "";
        Controladora unaControladora = new Controladora();

        unaControladora.CargoDatos();

        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║ Sistema de Gestión de Categorías de Productos ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Categorías                               ║");
            System.out.println("║   2- Proveedores                              ║");
            System.out.println("║   3- Productos                                ║");
            System.out.println("║   4- Stock                                    ║");
            System.out.println("║   5- Pedidos                                  ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Salir                                    ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    MenuCategorias();
                    break;
                case "2":
                    MenuProveedores();
                    break;
                case "3":
                    MenuProductos();
                    break;
                case "4":
                    MenuStock();
                    break;
                case "5":
                    MenuPedidos();
                    break;
            }
        }
        System.out.println("");
        System.out.println("<--- GRACIAS POR PREFERIRNOS!!! --->");
    }

    // Espera un enter para volver al menú
    public static void Pausa(){
        System.out.println("");
        System.out.println("Para volver presione enter");
        Scanner keyboard = new Scanner(System.in);
        keyboard.nextLine();
    }

    //#region Categorias
    public static void MenuCategorias(){
        String opcion = "";
        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║   Categorías                                  ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Agregar Categoría                        ║");
            System.out.println("║   2- Modificar Categoría                      ║");
            System.out.println("║   3- Eliminar Categoría                       ║");
            System.out.println("║   4- Ver Árbol de Categorías                  ║");
            System.out.println("║   5- Mover Categoría                          ║");
            System.out.println("║   6- Buscar Categoría por ID                  ║");
            System.out.println("║   7- Buscar Categoría por Nombre              ║");
            System.out.println("║   8- Reporte de Inventario por Rama           ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Volver                                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    AgregarCategoria();
                    break;
                case "2":
                    ModificarCategoria();
                    break;
                case "3":
                    EliminarCategoria();
                    break;
                case "4":
                    ListarCategorias();
                    break;
                case "5":
                    MoverCategoria();
                    break;
                case "6":
                    BuscarCategoriaPorId();
                    break;
                case "7":
                    BuscarCategoriaPorNombre();
                    break;
                case "8":
                    ReporteInventarioPorRama();
                    break;
            }
        }
    }

    public static void AgregarCategoria(){
        System.out.println("Ingresar una Categoria");

        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre: ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese la Descripcion: ");
        String descripcion = keyboard.nextLine();

        System.out.println("Ingrese el ID de la Categoria Padre (0 para crearla como raíz): ");
        int idCat = keyboard.nextInt();

        Categoria unaCategoria = new Categoria(id, nombre, descripcion);

        if(unaControladora.AgregarCategoria(unaCategoria, idCat)){
            System.out.println("Categoria agregada!! Ruta: " + unaCategoria.getRutaCompleta());
        }else{
            System.out.println("Ocurrio un Error al agregar!! (ID repetido o padre inexistente)");
        }
    }

    public static void ModificarCategoria(){
        System.out.println("Modificar una Categoria");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(id);

        if(unaCategoria == null || id == 0){
            System.out.println("No existe una categoría con ese ID");
            return;
        }

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre (actual: " + unaCategoria.getNombre() + "): ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese la Descripcion (actual: " + unaCategoria.getDescripcion() + "): ");
        String descripcion = keyboard.nextLine();

        if(unaControladora.ModificarCategoria(id, nombre, descripcion)){
            System.out.println("Categoria modificada!!");
        }else{
            System.out.println("Ocurrio un Error al modificar!!");
        }
    }

    public static void EliminarCategoria(){
        System.out.println("Eliminar una Categoria");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(id);

        if(unaCategoria == null || id == 0){
            System.out.println("No existe una categoría con ese ID");
            return;
        }

        // Validación recursiva antes de eliminar
        if(!unaCategoria.puedeSerEliminada()){
            System.out.println("No se puede eliminar: tiene " + unaCategoria.contarDescendientes()
                    + " subcategorías y " + unaCategoria.contarProductosTotales() + " productos en su rama.");
            return;
        }

        if(unaControladora.EliminarCategoria(id)){
            System.out.println("Categoria eliminada!!");
        }else{
            System.out.println("Ocurrio un Error al eliminar!!");
        }
    }

    public static void ListarCategorias(){
        System.out.println("Árbol de Categorías");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();
        Pausa();
    }

    public static void MoverCategoria(){
        System.out.println("Mover una Categoria");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID de la categoría a mover: ");
        int id = keyboard.nextInt();

        System.out.println("Ingrese el ID del nuevo padre (0 para dejarla como raíz): ");
        int idPadre = keyboard.nextInt();

        if(unaControladora.MoverCategoria(id, idPadre)){
            Categoria unaCategoria = unaControladora.BuscarCategoria(id);
            System.out.println("Categoria movida!! Nueva ruta: " + unaCategoria.getRutaCompleta()
                    + " (Nivel " + unaCategoria.getNivel() + ")");
        }else{
            System.out.println("No se pudo mover (ID inexistente o el destino está dentro de la misma rama)");
        }
    }

    public static void BuscarCategoriaPorId(){
        Controladora unaControladora = new Controladora();
        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(id);
        if(unaCategoria == null){
            System.out.println("No existe una categoría con ese ID");
        }else{
            MostrarDetalleCategoria(unaCategoria);
        }
        Pausa();
    }

    public static void BuscarCategoriaPorNombre(){
        Controladora unaControladora = new Controladora();
        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el nombre (o parte del nombre): ");
        String nombre = keyboard.nextLine();

        List<Categoria> resultados = unaControladora.BuscarCategoriasPorNombre(nombre);
        if(resultados.isEmpty()){
            System.out.println("No se encontraron categorías");
        }
        for (Categoria unaCat : resultados) {
            MostrarDetalleCategoria(unaCat);
            System.out.println("");
        }
        Pausa();
    }

    public static void MostrarDetalleCategoria(Categoria pCategoria){
        System.out.println(pCategoria);
        System.out.println("   Ruta: " + pCategoria.getRutaCompleta());
        System.out.println("   Nivel: " + pCategoria.getNivel() + " | Es hoja: " + (pCategoria.esHoja() ? "Sí" : "No"));
        System.out.println("   Productos (incluye subcategorías): " + pCategoria.contarProductosTotales());
    }

    public static void ReporteInventarioPorRama(){
        System.out.println("Reporte de Inventario por Rama");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID de la categoría (0 para todo el catálogo): ");
        int id = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(id);
        if(unaCategoria == null){
            System.out.println("No existe una categoría con ese ID");
            return;
        }
        System.out.println("");
        unaCategoria.mostrarReporteInventario(0, unaControladora.ListaStocks());
        System.out.println("");
        System.out.println("Valor total de la rama " + unaCategoria.getRutaCompleta() + ": $ "
                + String.format("%.2f", unaControladora.ValorInventarioPorRama(id)));
        Pausa();
    }
    //#endregion Categorias

    //#region Proveedores
    public static void MenuProveedores(){
        String opcion = "";
        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║   Proveedores                                 ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Agregar Proveedor                        ║");
            System.out.println("║   2- Modificar Proveedor                      ║");
            System.out.println("║   3- Eliminar Proveedor                       ║");
            System.out.println("║   4- Listar Proveedores                       ║");
            System.out.println("║   5- Productos por Proveedor                  ║");
            System.out.println("║   6- Estadísticas por Proveedor               ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Volver                                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    AgregarProveedor();
                    break;
                case "2":
                    ModificarProveedor();
                    break;
                case "3":
                    EliminarProveedor();
                    break;
                case "4":
                    ListarProveedores();
                    break;
                case "5":
                    ProductosPorProveedor();
                    break;
                case "6":
                    EstadisticasProveedores();
                    break;
            }
        }
    }

    public static void AgregarProveedor(){
        System.out.println("Ingresar una Proveedor");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre: ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese el Contacto: ");
        String contacto = keyboard.nextLine();

        System.out.println("Ingrese el Telefono: ");
        String telefono = keyboard.nextLine();

        System.out.println("Ingrese el Email: ");
        String email = keyboard.nextLine();

        System.out.println("Ingrese la Direccion: ");
        String direccion = keyboard.nextLine();

        Proveedor unProveedor = new Proveedor(id, nombre, contacto, telefono, email, direccion);

        Controladora unaControladora = new Controladora();

        if(unaControladora.AgregarProveedor(unProveedor)){
            System.out.println("Proveedor agregada!!");
        }else{
            System.out.println("Ocurrio un Error al agregar!!");
        }
    }

    public static void ModificarProveedor(){
        System.out.println("Modificar una Proveedor");
        Controladora unaControladora = new Controladora();

        for (Proveedor unaCat: unaControladora.ListaProveedores()) {
            System.out.println(unaCat);
        }
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Proveedor unProveedor = unaControladora.BuscarProveedor(id);

        if(unProveedor == null){
            System.out.println("No existe un Proveedor con ese ID");
            return;
        }

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre: ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese el Contacto: ");
        String contacto = keyboard.nextLine();

        System.out.println("Ingrese el Telefono: ");
        String telefono = keyboard.nextLine();

        System.out.println("Ingrese el Email: ");
        String email = keyboard.nextLine();

        System.out.println("Ingrese la Direccion: ");
        String direccion = keyboard.nextLine();

        if(unaControladora.ModificarProveedor(id, nombre, contacto, telefono, email, direccion)){
            System.out.println("Proveedor modificado!!");
        }else{
            System.out.println("Ocurrio un Error al modificar!!");
        }
    }

    public static void EliminarProveedor(){
        System.out.println("Eliminar una Proveedor");
        Controladora unaControladora = new Controladora();

        for (Proveedor unaCat: unaControladora.ListaProveedores()) {
            System.out.println(unaCat);
        }
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Proveedor unProveedor = unaControladora.BuscarProveedor(id);

        if(unProveedor == null){
            System.out.println("No existe un Proveedor con ese ID");
            return;
        }

        if(unaControladora.EliminarProveedor(id)){
            System.out.println("Proveedor eliminado!!");
        }else{
            System.out.println("No se puede eliminar: el proveedor tiene productos o pedidos asociados!!");
        }
    }

    public static void ListarProveedores(){
        System.out.println("Listado de Proveedores");
        Controladora unaControladora = new Controladora();
        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv);
        }
        Pausa();
    }

    public static void ProductosPorProveedor(){
        Controladora unaControladora = new Controladora();
        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv);
        }
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Proveedor: ");
        int id = keyboard.nextInt();

        Proveedor unProveedor = unaControladora.BuscarProveedor(id);
        if(unProveedor == null){
            System.out.println("No existe un Proveedor con ese ID");
            return;
        }

        System.out.println("Productos de " + unProveedor.getNombre() + ":");
        for (Producto unProd : unaControladora.ProductosPorProveedor(id)) {
            System.out.println(unProd);
        }
        Pausa();
    }

    public static void EstadisticasProveedores(){
        System.out.println("Cantidad de productos por proveedor");
        Controladora unaControladora = new Controladora();
        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv.getId() + " - " + unProv.getNombre() + ": "
                    + unProv.contarProductos() + " productos, "
                    + unaControladora.PedidosPorProveedor(unProv.getId()).size() + " pedidos");
        }
        Pausa();
    }
    //#endregion Proveedores

    //#region Productos
    public static void MenuProductos(){
        String opcion = "";
        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║   Productos                                   ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Agregar Producto                         ║");
            System.out.println("║   2- Modificar Producto                       ║");
            System.out.println("║   3- Eliminar Producto                        ║");
            System.out.println("║   4- Listar Productos                         ║");
            System.out.println("║   5- Buscar Productos por Categoría           ║");
            System.out.println("║   6- Filtrar Productos por Proveedor          ║");
            System.out.println("║   7- Productos con Stock Bajo                 ║");
            System.out.println("║   8- Calcular Precio con Descuento            ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Volver                                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    AgregarProducto();
                    break;
                case "2":
                    ModificarProducto();
                    break;
                case "3":
                    EliminarProducto();
                    break;
                case "4":
                    ListarProductos();
                    break;
                case "5":
                    BuscarProductosPorCategoria();
                    break;
                case "6":
                    ProductosPorProveedor();
                    break;
                case "7":
                    ProductosConStockBajo();
                    break;
                case "8":
                    AplicarDescuento();
                    break;
            }
        }
    }

    public static void AgregarProducto(){
        System.out.println("Ingresar un Producto");
        Controladora unaControladora = new Controladora();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre: ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese la Descripcion: ");
        String descripcion = keyboard.nextLine();

        // se lee como texto para aceptar "1500.50" o "1500,50"
        System.out.println("Ingrese el Precio: ");
        double precio = Double.parseDouble(keyboard.nextLine().replace(",", "."));

        // "dropdown" con el árbol indentado
        unaControladora.MostrarArbol();
        System.out.println("Ingrese el ID de la Categoria: ");
        int idCat = keyboard.nextInt();

        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv);
        }
        System.out.println("Ingrese el ID del Proveedor: ");
        int idProv = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(idCat);
        Proveedor unProveedor = unaControladora.BuscarProveedor(idProv);

        if(unaCategoria == null || idCat == 0 || unProveedor == null){
            System.out.println("Categoria o Proveedor inexistente!!");
            return;
        }

        Producto unProducto = new Producto(id, nombre, descripcion, precio, unaCategoria, unProveedor);

        if(!unaControladora.AgregarProducto(unProducto)){
            System.out.println("Ocurrio un Error al agregar!! (ID repetido)");
            return;
        }

        // cada producto tiene su stock
        System.out.println("Ingrese la cantidad inicial en stock: ");
        int cantidad = keyboard.nextInt();

        System.out.println("Ingrese el stock mínimo: ");
        int minimo = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("Ingrese la ubicación en depósito: ");
        String ubicacion = keyboard.nextLine();

        unaControladora.AgregarStock(new Stock(unaControladora.ProximoIdStock(), unProducto, cantidad, ubicacion, minimo));
        System.out.println("Producto agregado!! Categoría: " + unaCategoria.getRutaCompleta());
    }

    public static void ModificarProducto(){
        System.out.println("Modificar un Producto");
        Controladora unaControladora = new Controladora();

        for (Producto unProd: unaControladora.ListaProductos()) {
            System.out.println(unProd);
        }
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Producto unProducto = unaControladora.BuscarProducto(id);

        if(unProducto == null){
            System.out.println("No existe un Producto con ese ID");
            return;
        }

        keyboard.nextLine();
        System.out.println("Ingrese el Nombre (actual: " + unProducto.getNombre() + "): ");
        String nombre = keyboard.nextLine();

        System.out.println("Ingrese la Descripcion (actual: " + unProducto.getDescripcion() + "): ");
        String descripcion = keyboard.nextLine();

        System.out.println("Ingrese el Precio (actual: " + unProducto.getPrecio() + "): ");
        double precio = Double.parseDouble(keyboard.nextLine().replace(",", "."));

        unaControladora.MostrarArbol();
        System.out.println("Ingrese el ID de la Categoria (actual: " + unProducto.getCategoria().getId() + "): ");
        int idCat = keyboard.nextInt();

        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv);
        }
        System.out.println("Ingrese el ID del Proveedor (actual: " + unProducto.getProveedor().getId() + "): ");
        int idProv = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("¿Activo? (S/N): ");
        boolean activo = keyboard.nextLine().equalsIgnoreCase("S");

        if(unaControladora.ModificarProducto(id, nombre, descripcion, precio, idCat, idProv, activo)){
            System.out.println("Producto modificado!!");
        }else{
            System.out.println("Ocurrio un Error al modificar!! (Categoria o Proveedor inexistente)");
        }
    }

    public static void EliminarProducto(){
        System.out.println("Eliminar un Producto");
        Controladora unaControladora = new Controladora();

        for (Producto unProd: unaControladora.ListaProductos()) {
            System.out.println(unProd);
        }
        System.out.println("");

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        Producto unProducto = unaControladora.BuscarProducto(id);

        if(unProducto == null){
            System.out.println("No existe un Producto con ese ID");
            return;
        }

        if(unaControladora.EliminarProducto(id)){
            System.out.println("Producto eliminado (y su stock asociado)!!");
        }else{
            System.out.println("Ocurrio un Error al eliminar!!");
        }
    }

    public static void ListarProductos(){
        System.out.println("Listado de Productos");
        Controladora unaControladora = new Controladora();
        for (Producto unProd: unaControladora.ListaProductos()) {
            System.out.println(unProd);
        }
        Pausa();
    }

    public static void BuscarProductosPorCategoria(){
        System.out.println("Buscar Productos por Categoría (incluye subcategorías)");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID de la Categoria: ");
        int idCat = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(idCat);
        if(unaCategoria == null){
            System.out.println("No existe una categoría con ese ID");
            return;
        }

        List<Producto> productos = unaControladora.ProductosPorCategoria(idCat);
        System.out.println(productos.size() + " productos en " + unaCategoria.getRutaCompleta() + ":");
        for (Producto unProd : productos) {
            System.out.println(unProd);
        }
        Pausa();
    }

    public static void ProductosConStockBajo(){
        System.out.println("Productos con Stock Bajo");
        Controladora unaControladora = new Controladora();
        for (Producto unProd : unaControladora.ProductosConStockBajo()) {
            Stock unStock = unaControladora.BuscarStockPorProducto(unProd.getId());
            System.out.println("⚠ " + unProd.getId() + " - " + unProd.getNombre()
                    + " | Cant: " + unStock.getCantidad() + " (mín. " + unStock.getStockMinimo() + ")");
        }
        Pausa();
    }

    public static void AplicarDescuento(){
        Controladora unaControladora = new Controladora();
        for (Producto unProd: unaControladora.ListaProductos()) {
            System.out.println(unProd);
        }

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Producto: ");
        int id = keyboard.nextInt();

        Producto unProducto = unaControladora.BuscarProducto(id);
        if(unProducto == null){
            System.out.println("No existe un Producto con ese ID");
            return;
        }

        keyboard.nextLine();
        System.out.println("Ingrese el porcentaje de descuento: ");
        double porcentaje = Double.parseDouble(keyboard.nextLine().replace(",", "."));

        System.out.println(unProducto.getNombre() + ": $" + String.format("%.2f", unProducto.getPrecio())
                + " -> con " + porcentaje + "% de descuento: $" + String.format("%.2f", unProducto.aplicarDescuento(porcentaje)));
        Pausa();
    }
    //#endregion Productos

    //#region Stock
    public static void MenuStock(){
        String opcion = "";
        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║   Stock                                       ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Ver Inventario Completo                  ║");
            System.out.println("║   2- Agregar Unidades                         ║");
            System.out.println("║   3- Descontar Unidades                       ║");
            System.out.println("║   4- Modificar Ubicación / Stock Mínimo       ║");
            System.out.println("║   5- Valor Total del Inventario               ║");
            System.out.println("║   6- Filtrar Stock por Categoría              ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Volver                                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    ListarStock();
                    break;
                case "2":
                    IngresarUnidades();
                    break;
                case "3":
                    DescontarUnidades();
                    break;
                case "4":
                    ModificarStock();
                    break;
                case "5":
                    ValorTotalInventario();
                    break;
                case "6":
                    StockPorCategoria();
                    break;
            }
        }
    }

    public static void MostrarStocks(){
        Controladora unaControladora = new Controladora();
        for (Stock unStock: unaControladora.ListaStocks()) {
            System.out.println(unStock);
        }
    }

    public static void ListarStock(){
        System.out.println("Inventario Completo");
        MostrarStocks();
        Pausa();
    }

    public static void IngresarUnidades(){
        System.out.println("Agregar unidades al Stock");
        Controladora unaControladora = new Controladora();
        MostrarStocks();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Stock: ");
        int id = keyboard.nextInt();

        System.out.println("Ingrese la cantidad a agregar: ");
        int cantidad = keyboard.nextInt();

        if(unaControladora.IngresarUnidades(id, cantidad)){
            System.out.println("Stock actualizado!! " + unaControladora.BuscarStock(id));
        }else{
            System.out.println("Ocurrio un Error (ID inexistente o cantidad inválida)!!");
        }
    }

    public static void DescontarUnidades(){
        System.out.println("Descontar unidades del Stock");
        Controladora unaControladora = new Controladora();
        MostrarStocks();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Stock: ");
        int id = keyboard.nextInt();

        System.out.println("Ingrese la cantidad a descontar: ");
        int cantidad = keyboard.nextInt();

        if(unaControladora.DescontarUnidades(id, cantidad)){
            Stock unStock = unaControladora.BuscarStock(id);
            System.out.println("Stock actualizado!! " + unStock);
            if(unStock.verificarStockBajo()){
                System.out.println("⚠ ATENCIÓN: el producto quedó por debajo del stock mínimo");
            }
        }else{
            System.out.println("Ocurrio un Error (ID inexistente o stock insuficiente)!!");
        }
    }

    public static void ModificarStock(){
        System.out.println("Modificar Stock");
        Controladora unaControladora = new Controladora();
        MostrarStocks();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Stock: ");
        int id = keyboard.nextInt();

        if(unaControladora.BuscarStock(id) == null){
            System.out.println("No existe un Stock con ese ID");
            return;
        }

        keyboard.nextLine();
        System.out.println("Ingrese la ubicación: ");
        String ubicacion = keyboard.nextLine();

        System.out.println("Ingrese el stock mínimo: ");
        int minimo = keyboard.nextInt();

        if(unaControladora.ModificarStock(id, ubicacion, minimo)){
            System.out.println("Stock modificado!!");
        }else{
            System.out.println("Ocurrio un Error al modificar!!");
        }
    }

    public static void ValorTotalInventario(){
        Controladora unaControladora = new Controladora();
        System.out.println("Valor total del inventario: $ " + String.format("%.2f", unaControladora.ValorTotalInventario()));
        Pausa();
    }

    public static void StockPorCategoria(){
        System.out.println("Filtrar Stock por Categoría (incluye subcategorías)");
        Controladora unaControladora = new Controladora();
        unaControladora.MostrarArbol();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID de la Categoria: ");
        int idCat = keyboard.nextInt();

        Categoria unaCategoria = unaControladora.BuscarCategoria(idCat);
        if(unaCategoria == null){
            System.out.println("No existe una categoría con ese ID");
            return;
        }

        System.out.println("Stock de " + unaCategoria.getRutaCompleta() + ":");
        for (Stock unStock : unaControladora.StocksPorCategoria(idCat)) {
            System.out.println(unStock);
        }
        Pausa();
    }
    //#endregion Stock

    //#region Pedidos
    public static void MenuPedidos(){
        String opcion = "";
        while(!opcion.equals("0")){
            System.out.println("");
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║   Pedidos                                     ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   1- Crear Pedido                             ║");
            System.out.println("║   2- Listar Pedidos                           ║");
            System.out.println("║   3- Agregar Producto a un Pedido             ║");
            System.out.println("║   4- Quitar Producto de un Pedido             ║");
            System.out.println("║   5- Cambiar Estado de un Pedido              ║");
            System.out.println("║   6- Eliminar Pedido                          ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║   0- Volver                                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            Scanner keyboard = new Scanner(System.in);
            opcion = keyboard.nextLine();

            switch (opcion){
                case "1":
                    CrearPedido();
                    break;
                case "2":
                    ListarPedidos();
                    break;
                case "3":
                    AgregarDetallePedido();
                    break;
                case "4":
                    EliminarDetallePedido();
                    break;
                case "5":
                    CambiarEstadoPedido();
                    break;
                case "6":
                    EliminarPedido();
                    break;
            }
        }
    }

    public static void MostrarPedidos(){
        Controladora unaControladora = new Controladora();
        for (Pedido unPedido: unaControladora.ListaPedidos()) {
            System.out.println(unPedido);
            System.out.println("");
        }
    }

    // Pide productos al usuario hasta que ingrese 0
    public static void CargarDetalles(int pIdPedido){
        Controladora unaControladora = new Controladora();
        Pedido unPedido = unaControladora.BuscarPedido(pIdPedido);
        Scanner keyboard = new Scanner(System.in);

        System.out.println("Productos de " + unPedido.getProveedor().getNombre() + ":");
        for (Producto unProd : unPedido.getProveedor().getProductos()) {
            System.out.println(unProd.getId() + " - " + unProd.getNombre() + " ($" + unProd.getPrecio() + ")");
        }

        int idProducto = -1;
        while(idProducto != 0){
            System.out.println("Ingrese el ID del Producto (0 para terminar): ");
            idProducto = keyboard.nextInt();
            if(idProducto == 0){
                break;
            }

            System.out.println("Ingrese la cantidad: ");
            int cantidad = keyboard.nextInt();

            keyboard.nextLine();
            System.out.println("Ingrese el precio unitario de compra: ");
            double precio = Double.parseDouble(keyboard.nextLine().replace(",", "."));

            if(unaControladora.AgregarDetallePedido(pIdPedido, idProducto, cantidad, precio)){
                System.out.println("Agregado!! Total del pedido: $" + String.format("%.2f", unPedido.getTotal()));
            }else{
                System.out.println("No se pudo agregar (producto inexistente o de otro proveedor)");
            }
        }
    }

    public static void CrearPedido(){
        System.out.println("Crear un Pedido");
        Controladora unaControladora = new Controladora();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID: ");
        int id = keyboard.nextInt();

        for (Proveedor unProv: unaControladora.ListaProveedores()) {
            System.out.println(unProv);
        }
        System.out.println("Ingrese el ID del Proveedor: ");
        int idProv = keyboard.nextInt();

        Proveedor unProveedor = unaControladora.BuscarProveedor(idProv);
        if(unProveedor == null){
            System.out.println("No existe un Proveedor con ese ID");
            return;
        }

        Pedido unPedido = new Pedido(id, unProveedor);
        if(!unaControladora.AgregarPedido(unPedido)){
            System.out.println("Ocurrio un Error al agregar!! (ID repetido)");
            return;
        }

        CargarDetalles(id);
        System.out.println("Pedido creado!!");
        System.out.println(unPedido);
    }

    public static void ListarPedidos(){
        System.out.println("Listado de Pedidos");
        MostrarPedidos();
        Pausa();
    }

    public static void AgregarDetallePedido(){
        Controladora unaControladora = new Controladora();
        MostrarPedidos();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Pedido: ");
        int id = keyboard.nextInt();

        Pedido unPedido = unaControladora.BuscarPedido(id);
        if(unPedido == null || !unPedido.getEstado().equals(Pedido.PENDIENTE)){
            System.out.println("No existe un pedido pendiente con ese ID");
            return;
        }
        CargarDetalles(id);
    }

    public static void EliminarDetallePedido(){
        Controladora unaControladora = new Controladora();
        MostrarPedidos();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Pedido: ");
        int id = keyboard.nextInt();

        System.out.println("Ingrese el ID del Detalle: ");
        int idDetalle = keyboard.nextInt();

        if(unaControladora.EliminarDetallePedido(id, idDetalle)){
            System.out.println("Detalle eliminado!! " + unaControladora.BuscarPedido(id));
        }else{
            System.out.println("No se pudo eliminar (pedido/detalle inexistente o pedido no pendiente)");
        }
    }

    public static void CambiarEstadoPedido(){
        Controladora unaControladora = new Controladora();
        MostrarPedidos();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Pedido: ");
        int id = keyboard.nextInt();

        keyboard.nextLine();
        System.out.println("Nuevo estado: 1- Recibido  2- Cancelado");
        String opcion = keyboard.nextLine();

        String estado = "";
        switch (opcion){
            case "1":
                estado = Pedido.RECIBIDO;
                break;
            case "2":
                estado = Pedido.CANCELADO;
                break;
        }

        if(unaControladora.CambiarEstadoPedido(id, estado)){
            System.out.println("Estado cambiado a " + estado.toUpperCase() + "!!");
            if(estado.equals(Pedido.RECIBIDO)){
                System.out.println("Stock actualizado automáticamente.");
            }
        }else{
            System.out.println("No se pudo cambiar el estado (solo se modifican pedidos pendientes)");
        }
    }

    public static void EliminarPedido(){
        Controladora unaControladora = new Controladora();
        MostrarPedidos();

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Ingrese el ID del Pedido: ");
        int id = keyboard.nextInt();

        if(unaControladora.EliminarPedido(id)){
            System.out.println("Pedido eliminado!!");
        }else{
            System.out.println("No se pudo eliminar (inexistente o ya recibido)");
        }
    }
    //#endregion Pedidos

}
