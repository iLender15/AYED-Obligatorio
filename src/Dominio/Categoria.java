package Dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;
import java.util.Queue;

/*
 * ============================================================
 *  CLASE Categoria  -  ÁRBOL N-ARIO
 * ============================================================
 *  Cada nodo puede tener ILIMITADOS hijos (no está limitado a 2
 *  como un árbol binario).
 *
 *  Ejemplo de estructura:
 *
 *  Electrónica (raíz)
 *  ├── Celulares
 *  │   ├── Samsung
 *  │   └── iPhone
 *  ├── Computadoras
 *  │   ├── Laptops
 *  │   │   ├── Gaming
 *  │   │   └── Ultrabooks
 *  │   └── Desktop
 *  └── Audio
 *
 *  Conversión a Java de la versión original en PHP.
 * ============================================================
 */
public class Categoria {

    // ----- Atributos -----
    private int id;
    private String nombre;
    private String descripcion;
    private Categoria categoriaPadre;          // referencia al nodo padre
    private List<Categoria> subcategorias;     // lista de hijos (N-ario)
    private int nivel;                         // profundidad en el árbol
    private List<Producto> productos;          // productos asignados directamente a esta categoría

    // ----- Constructores -----
    public Categoria(int id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoriaPadre = null;
        this.subcategorias = new ArrayList<Categoria>();
        this.nivel = 0;
        this.productos = new ArrayList<Producto>();
    }

    public Categoria(int id, String nombre) {
        this(id, nombre, "");
    }

    // ============================================================
    //  OPERACIONES BÁSICAS DEL ÁRBOL
    // ============================================================

    // Agregar una subcategoría (hijo). Operación clave del árbol N-ario.
    public void agregarSubcategoria(Categoria categoria) {
        this.subcategorias.add(categoria);
        categoria.setCategoriaPadre(this);
        categoria.setNivel(this.nivel + 1);
    }

    // Eliminar una subcategoría por ID (solo entre los hijos directos)
    public boolean eliminarSubcategoria(int id) {
        for (int i = 0; i < subcategorias.size(); i++) {
            if (subcategorias.get(i).getId() == id) {
                subcategorias.remove(i);
                return true;
            }
        }
        return false;
    }

    // Mover esta categoría a un nuevo padre
    public void moverA(Categoria nuevoPadre) {
        // la saco de mi padre actual
        if (this.categoriaPadre != null) {
            this.categoriaPadre.eliminarSubcategoria(this.id);
        }
        // la cuelgo del nuevo padre
        nuevoPadre.agregarSubcategoria(this);
    }

    // ============================================================
    //  PRODUCTOS DE LA CATEGORÍA
    // ============================================================

    // Asocia un producto a esta categoría (solo a este nodo)
    public void agregarProducto(Producto producto) {
        this.productos.add(producto);
    }

    // Quita un producto de esta categoría (por ID)
    public boolean quitarProducto(Producto producto) {
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getId() == producto.getId()) {
                productos.remove(i);
                return true;
            }
        }
        return false;
    }

    // ============================================================
    //  RECORRIDOS
    // ============================================================

    // MOSTRAR ÁRBOL (pre-orden): nodo, nivel y productos totales de la rama.
    // indent = cantidad de sangrías con la que se dibuja este nodo.
    public void mostrarArbol(int indent) {
        String sangria = "    ".repeat(indent);
        System.out.println(sangria + "📁 " + this.nombre + " [ID: " + this.id + "] (Nivel " + this.nivel
                + ") - " + this.contarProductosTotales() + " productos");
        for (Categoria sub : subcategorias) {      // caso recursivo: cada hijo un nivel más adentro
            sub.mostrarArbol(indent + 1);
        }
    }

    // PRE-ORDEN: primero el nodo, luego sus hijos (muestra la jerarquía)
    private void recorridoPreOrden(int nivel) {
        String indent = "  ".repeat(nivel);
        System.out.println(indent + this.nombre + " (ID: " + this.id + ")");
        for (Categoria sub : subcategorias) {
            sub.recorridoPreOrden(nivel + 1);
        }
    }
    public void recorridoPreOrden() {
        recorridoPreOrden(0);
    }

    // POST-ORDEN: primero los hijos, luego el nodo (útil para eliminar)
    public void recorridoPostOrden(int nivel) {
        for (Categoria sub : subcategorias) {
            sub.recorridoPostOrden(nivel + 1);
        }
        String indent = "  ".repeat(nivel);
        System.out.println(indent + this.nombre + " (ID: " + this.id + ")");
    }
    public void recorridoPostOrden() {
        recorridoPostOrden(0);
    }

    // POR NIVELES (BFS, recorrido en anchura) usando una cola
    public static void recorridoPorNiveles(Categoria raiz) {
        Queue<Categoria> cola = new LinkedList<Categoria>();
        cola.add(raiz);
        while (!cola.isEmpty()) {
            Categoria actual = cola.poll();
            System.out.println(actual.getRutaCompleta());
            System.out.println(actual.getNombre() + " [" + actual.getId() + "] (Nivel " + actual.getNivel() + ")");
            for (Categoria hijo : actual.getSubcategorias()) {
                cola.add(hijo);
            }
        }
    }

    // ============================================================
    //  BÚSQUEDAS
    // ============================================================

    // Buscar por ID (DFS, búsqueda en profundidad). Devuelve el nodo o null.
    public Categoria buscarPorId(int id) {
        if (this.id == id) {                   // caso base: soy yo
            return this;
        }
        for (Categoria sub : subcategorias) {  // busco en cada subárbol
            Categoria resultado = sub.buscarPorId(id);
            if (resultado != null) {
                return resultado;
            }
        }
        return null;                           // no está en este subárbol
    }

    // Buscar por nombre (coincidencia parcial, sin distinguir mayúsculas)
    public List<Categoria> buscarPorNombre(String nombre) {
        List<Categoria> resultados = new ArrayList<Categoria>();
        buscarPorNombre(nombre, resultados);
        return resultados;
    }
    private void buscarPorNombre(String nombre, List<Categoria> resultados) {
        if (this.nombre.toLowerCase().contains(nombre.toLowerCase())) {
            resultados.add(this);
        }
        for (Categoria sub : subcategorias) {
            sub.buscarPorNombre(nombre, resultados);
        }
    }

    // ============================================================
    //  MÉTRICAS DEL ÁRBOL
    // ============================================================

    // Altura del subárbol = distancia máxima hasta una hoja (una hoja = 0)
    public int calcularAltura() {
        if (subcategorias.isEmpty()) {         // caso base
            return 0;
        }
        int alturaMaxima = 0;
        for (Categoria sub : subcategorias) {
            int altura = sub.calcularAltura();
            if (altura > alturaMaxima) {
                alturaMaxima = altura;
            }
        }
        return 1 + alturaMaxima;
    }

    // Cantidad total de nodos que descienden de este (directos + indirectos)
    public int contarDescendientes() {
        int count = 0;
        for (Categoria sub : subcategorias) {
            count++;                           // cuento el hijo
            count += sub.contarDescendientes(); // + sus descendientes
        }
        return count;
    }

    // Cantidad de hojas (nodos sin hijos) en el subárbol
    public int contarHojas() {
        if (subcategorias.isEmpty()) {
            return 1;
        }
        int count = 0;
        for (Categoria sub : subcategorias) {
            count += sub.contarHojas();
        }
        return count;
    }

    // ¿Es hoja? (no tiene hijos)
    public boolean esHoja() {
        return subcategorias.isEmpty();
    }

    // ¿Es raíz? (no tiene padre)
    public boolean esRaiz() {
        return this.categoriaPadre == null;
    }

    // CONTADOR RECURSIVO (6.2): productos propios + productos de todas las subcategorías
    public int contarProductosTotales() {
        int total = productos.size();              // mis productos
        for (Categoria sub : subcategorias) {
            total += sub.contarProductosTotales(); // + los de cada subárbol
        }
        return total;
    }

    // BÚSQUEDA RECURSIVA (6.1): todos los productos de esta categoría y sus subcategorías
    public List<Producto> getProductosRecursivo() {
        List<Producto> resultado = new ArrayList<Producto>();
        getProductosRecursivo(resultado);
        return resultado;
    }
    private void getProductosRecursivo(List<Producto> resultado) {
        resultado.addAll(this.productos);          // agrego los míos
        for (Categoria sub : subcategorias) {
            sub.getProductosRecursivo(resultado);  // y los de cada hijo
        }
    }

    // ¿Hay algún producto en esta categoría o en cualquier nivel inferior?
    public boolean tieneProductosEnRama() {
        if (!productos.isEmpty()) {                // caso base: tengo productos
            return true;
        }
        for (Categoria sub : subcategorias) {
            if (sub.tieneProductosEnRama()) {
                return true;
            }
        }
        return false;
    }

    // VALIDACIÓN DE ELIMINACIÓN (6.3): se verifica recursivamente que no haya
    // subcategorías ni productos en ningún nivel inferior.
    public boolean puedeSerEliminada() {
        return subcategorias.isEmpty() && !tieneProductosEnRama();
    }

    // REPORTE DE INVENTARIO POR RAMA (6.4): valor del stock de mis productos
    // + el valor del inventario de cada subcategoría (recursivo).
    public double calcularValorInventario(List<Stock> stocks) {
        double total = 0;
        for (Producto unProducto : productos) {
            for (Stock unStock : stocks) {
                if (unStock.getProducto().getId() == unProducto.getId()) {
                    total += unStock.calcularValorTotal();
                }
            }
        }
        for (Categoria sub : subcategorias) {
            total += sub.calcularValorInventario(stocks);
        }
        return total;
    }

    // Muestra el reporte de inventario de la rama, indentado como el árbol
    public void mostrarReporteInventario(int indent, List<Stock> stocks) {
        String sangria = "    ".repeat(indent);
        System.out.println(sangria + "📁 " + this.nombre + " -> $ " + String.format("%.2f", calcularValorInventario(stocks)));
        for (Categoria sub : subcategorias) {
            sub.mostrarReporteInventario(indent + 1, stocks);
        }
    }

    // ¿Existe ciclo? Sube por los padres buscando al objetivo.
    // Sirve para evitar mover una categoría dentro de su propia descendencia.
    public boolean existeCiclo(Categoria objetivo) {
        if (this.id == objetivo.getId()) {
            return true;
        }
        if (this.categoriaPadre == null) {
            return false;
        }
        return this.categoriaPadre.existeCiclo(objetivo);
    }

    // ============================================================
    //  NAVEGACIÓN
    // ============================================================

    // Ruta completa desde la raíz, ej.: "Electrónica > Computadoras > Laptops"
    public String getRutaCompleta(String separador) {
        LinkedList<String> ruta = new LinkedList<String>();
        Categoria actual = this;
        while (actual != null) {
            ruta.addFirst(actual.getNombre());     // voy agregando al principio
            actual = actual.getCategoriaPadre();
        }
        return String.join(separador, ruta);
    }
    public String getRutaCompleta() {
        return getRutaCompleta(" > ");
    }

    // Lista de ancestros, desde la raíz hasta el padre directo
    public List<Categoria> getAncestros() {
        List<Categoria> ancestros = new ArrayList<Categoria>();
        Categoria actual = this.categoriaPadre;
        while (actual != null) {
            ancestros.add(actual);
            actual = actual.getCategoriaPadre();
        }
        java.util.Collections.reverse(ancestros);
        return ancestros;
    }

    // Hermanos: nodos que comparten el mismo padre
    public List<Categoria> getHermanos() {
        List<Categoria> hermanos = new ArrayList<Categoria>();
        if (this.categoriaPadre == null) {
            return hermanos;
        }
        for (Categoria hijo : this.categoriaPadre.getSubcategorias()) {
            if (hijo.getId() != this.id) {
                hermanos.add(hijo);
            }
        }
        return hermanos;
    }

    // ============================================================
    //  SERIALIZACIÓN A JSON (sin librerías externas)
    // ============================================================
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(id).append(",");
        sb.append("\"nombre\":\"").append(escapar(nombre)).append("\",");
        sb.append("\"descripcion\":\"").append(escapar(descripcion)).append("\",");
        sb.append("\"nivel\":").append(nivel).append(",");
        sb.append("\"subcategorias\":[");
        for (int i = 0; i < subcategorias.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(subcategorias.get(i).toJson());
        }
        sb.append("]}");
        return sb.toString();
    }
    private String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ============================================================
    //  GETTERS Y SETTERS
    // ============================================================
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public Categoria getCategoriaPadre() { return categoriaPadre; }
    public List<Categoria> getSubcategorias() { return subcategorias; }
    public int getNivel() { return nivel; }
    public List<Producto> getProductos() { return productos; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setCategoriaPadre(Categoria padre) { this.categoriaPadre = padre; }

    // Al cambiar el nivel, se actualiza recursivamente el de todos los hijos
    public void setNivel(int nivel) {
        this.nivel = nivel;
        for (Categoria sub : subcategorias) {
            sub.setNivel(nivel + 1);
        }
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " : " + descripcion;
    }

    // ============================================================
    //  EJEMPLO DE USO (se puede ejecutar: java Dominio.Categoria)
    // ============================================================
    public static void main(String[] args) {
        // categorías raíz
        Categoria electronica = new Categoria(1, "Electrónica", "Productos electrónicos");

        // subcategorías de Electrónica
        Categoria celulares = new Categoria(4, "Celulares", "Smartphones");
        Categoria computadoras = new Categoria(5, "Computadoras", "PCs y laptops");
        Categoria audio = new Categoria(6, "Audio", "Auriculares y parlantes");
        electronica.agregarSubcategoria(celulares);
        electronica.agregarSubcategoria(computadoras);
        electronica.agregarSubcategoria(audio);

        // sub-subcategorías de Computadoras
        Categoria laptops = new Categoria(7, "Laptops", "Computadoras portátiles");
        Categoria desktop = new Categoria(8, "Desktop", "PCs de escritorio");
        computadoras.agregarSubcategoria(laptops);
        computadoras.agregarSubcategoria(desktop);

        // sub-sub-subcategorías de Laptops
        laptops.agregarSubcategoria(new Categoria(9, "Gaming", "Laptops para juegos"));
        laptops.agregarSubcategoria(new Categoria(10, "Ultrabooks", "Laptops ultraligeras"));

        // subcategorías de Celulares
        celulares.agregarSubcategoria(new Categoria(11, "Samsung", "Celulares Samsung"));
        celulares.agregarSubcategoria(new Categoria(12, "iPhone", "Celulares Apple"));

        System.out.println("=== 1) Recorrido Pre-Orden ===");
        electronica.recorridoPreOrden();

        System.out.println("\n=== 2) Buscar por ID (9) ===");
        Categoria encontrada = electronica.buscarPorId(9);
        if (encontrada != null) {
            System.out.println("Encontrada: " + encontrada.getNombre());
            System.out.println("Ruta completa: " + encontrada.getRutaCompleta());
        }

        System.out.println("\n=== 3) Altura del árbol ===");
        System.out.println("Altura de Electrónica: " + electronica.calcularAltura());

        System.out.println("\n=== 4) Contar descendientes ===");
        System.out.println("Total de categorías bajo Electrónica: " + electronica.contarDescendientes());

        System.out.println("\n=== 5) Buscar por nombre ('lap') ===");
        for (Categoria c : electronica.buscarPorNombre("lap")) {
            System.out.println("  - " + c.getNombre() + " (" + c.getRutaCompleta() + ")");
        }

        System.out.println("\n=== 6) ¿Es hoja? ===");
        System.out.println("Gaming es hoja: " + (electronica.buscarPorId(9).esHoja() ? "Sí" : "No"));
        System.out.println("Computadoras es hoja: " + (computadoras.esHoja() ? "Sí" : "No"));

        System.out.println("\n=== 7) Hermanos de Laptops ===");
        for (Categoria h : laptops.getHermanos()) {
            System.out.println("  - " + h.getNombre());
        }

        System.out.println("\n=== 8) Recorrido por Niveles (BFS) ===");
        recorridoPorNiveles(electronica);

        System.out.println("\n=== 9) Exportar a JSON ===");
        System.out.println(electronica.toJson());
    }
}
