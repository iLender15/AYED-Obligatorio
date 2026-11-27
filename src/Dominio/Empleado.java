package Dominio;
import java.util.ArrayList;
import java.util.List;

public class Empleado {

    // ----- Atributos -----
    private int id;
    private String nombre;
    private String apellido;
    private String cargo;
    private double salario;

    private Empleado jefe;                 // nodo padre (null si es la raíz)
    private List<Empleado> subordinados;   // nodos hijos (la lista de N hijos)

    // ----- Constructor -----
    public Empleado(int id, String nombre, String apellido, String cargo, double salario) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cargo = cargo;
        this.salario = salario;
        this.jefe = null;
        this.subordinados = new ArrayList<Empleado>();
    }

    // ============================================================
    //  AGREGAR UN HIJO (un subordinado) al nodo
    // ============================================================
    public void agregarSubordinado(Empleado e) {
        e.jefe = this;                 // yo soy el jefe del nuevo empleado
        this.subordinados.add(e);      // lo agrego a mi lista de hijos
    }

    // true si el nodo no tiene hijos (es una hoja del árbol)
    public boolean esHoja() {
        return this.subordinados.isEmpty();
    }

    // ============================================================
    //  RECORRIDO: mostrar el organigrama (pre-orden, indentado)
    //  Se visita primero el nodo y luego, recursivamente, cada hijo.
    // ============================================================
    public void mostrarOrganigrama(int nivel) {
        // sangría según la profundidad en el árbol
        for (int i = 0; i < nivel; i++) {
            System.out.print("    ");
        }
        System.out.println("- " + nombre + " " + apellido + " (" + cargo + ")");

        // caso recursivo: lo mismo para cada subordinado, un nivel más abajo
        for (Empleado sub : subordinados) {
            sub.mostrarOrganigrama(nivel + 1);
        }
    }

    // ============================================================
    //  BÚSQUEDA recursiva por id (DFS en el subárbol)
    //  Devuelve el Empleado o null si no está.
    // ============================================================
    public Empleado buscarPorId(int idBuscado) {
        if (this.id == idBuscado) {        // caso base: soy yo
            return this;
        }
        for (Empleado sub : subordinados) {    // busco en cada subárbol
            Empleado encontrado = sub.buscarPorId(idBuscado);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;                       // no está en este subárbol
    }

    // ============================================================
    //  CONTAR subordinados totales (directos + indirectos)
    //  = cantidad de nodos que cuelgan de este, sin contarse a sí mismo.
    // ============================================================
    public int contarSubordinados() {
        int total = subordinados.size();           // mis hijos directos
        for (Empleado sub : subordinados) {
            total += sub.contarSubordinados();      // + los subordinados de cada hijo
        }
        return total;
    }

    // ============================================================
    //  SUMAR la masa salarial de un área
    //  = mi salario + el de toda mi descendencia.
    // ============================================================
    public double sumarMasaSalarial() {
        double total = this.salario;               // mi propio salario
        for (Empleado sub : subordinados) {
            total += sub.sumarMasaSalarial();       // + el de cada subárbol
        }
        return total;
    }

    // ============================================================
    //  ALTURA del subárbol (cantidad de niveles bajo este nodo)
    //  Una hoja tiene altura 0.
    // ============================================================
    public int alturaSubarbol() {
        if (esHoja()) {
            return 0;                              // caso base
        }
        int maxAltura = 0;
        for (Empleado sub : subordinados) {
            int altura = sub.alturaSubarbol();
            if (altura > maxAltura) {
                maxAltura = altura;                // me quedo con la rama más profunda
            }
        }
        return maxAltura + 1;
    }

    // ============================================================
    //  CADENA DE MANDO: ruta desde este empleado hasta la raíz
    //  (sube por el jefe hasta el Gerente General).
    // ============================================================
    public String cadenaDeMando() {
        String cadena = this.cargo + " (" + nombre + ")";
        Empleado actual = this.jefe;
        while (actual != null) {
            cadena += "  <-  " + actual.cargo + " (" + actual.nombre + ")";
            actual = actual.jefe;
        }
        return cadena;
    }

    // ----- getters básicos -----
    public int getId() { return id; }
    public String getNombre() { return nombre; }

    // ============================================================
    //  MAIN de prueba: arma el organigrama de ejemplo y lo usa
    // ============================================================
    public static void main(String[] args) {
        // --- nodos ---
        Empleado laura  = new Empleado(1,  "Laura",     "Méndez",    "Gerente General",          150000);
        Empleado diego  = new Empleado(2,  "Diego",     "Pérez",     "Gerente de Tecnología",    120000);
        Empleado ana    = new Empleado(3,  "Ana",       "Rodríguez", "Líder de Desarrollo",       90000);
        Empleado martin = new Empleado(4,  "Martín",    "Silva",     "Programador",               60000);
        Empleado sofia  = new Empleado(5,  "Sofía",     "Castro",    "Programadora",              60000);
        Empleado pablo  = new Empleado(6,  "Pablo",     "Gómez",     "Líder de Infraestructura",  90000);
        Empleado lucia  = new Empleado(7,  "Lucía",     "Fernández", "Administradora de Redes",   65000);
        Empleado caro   = new Empleado(8,  "Carolina",  "Díaz",      "Gerente Comercial",        120000);
        Empleado jorge  = new Empleado(9,  "Jorge",     "Núñez",     "Vendedor",                  55000);
        Empleado valen  = new Empleado(10, "Valentina", "Rossi",     "Vendedora",                 55000);
        Empleado fer    = new Empleado(11, "Fernando",  "López",     "Gerente de RRHH",          120000);
        Empleado cami   = new Empleado(12, "Camila",    "Torres",    "Analista de RRHH",          70000);

        // --- armado del árbol (quién depende de quién) ---
        laura.agregarSubordinado(diego);
        laura.agregarSubordinado(caro);
        laura.agregarSubordinado(fer);

        diego.agregarSubordinado(ana);
        diego.agregarSubordinado(pablo);
        ana.agregarSubordinado(martin);
        ana.agregarSubordinado(sofia);
        pablo.agregarSubordinado(lucia);

        caro.agregarSubordinado(jorge);
        caro.agregarSubordinado(valen);

        fer.agregarSubordinado(cami);

        // --- pruebas ---
        System.out.println("===== ORGANIGRAMA =====");
        laura.mostrarOrganigrama(0);

        System.out.println("\n===== CONSULTAS RECURSIVAS =====");
        System.out.println("Subordinados totales de Laura (Gte. General): " + laura.contarSubordinados());
        System.out.println("Subordinados totales de Diego (Gte. Tecnología): " + diego.contarSubordinados());
        System.out.println("Masa salarial del área de Diego: $" + diego.sumarMasaSalarial());
        System.out.println("Altura del organigrama: " + laura.alturaSubarbol() + " niveles");

        System.out.println("\n===== BÚSQUEDA + CADENA DE MANDO =====");
        Empleado buscado = laura.buscarPorId(5);
        if (buscado != null) {
            System.out.println("Encontrado: " + buscado.getNombre());
            System.out.println("Cadena de mando: " + buscado.cadenaDeMando());
        } else {
            System.out.println("Empleado no encontrado.");
        }
    }
}