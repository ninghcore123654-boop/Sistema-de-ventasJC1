package sistema_venta_electronico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Sistema_Venta_Electronico {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        Cliente clienteActivo = null;
        List<Producto> productos;
        int opcion;

        do {
            mostrarMenu(clienteActivo);
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {

                case 1:
                    if (clienteActivo != null) {
                        System.out.println(
                                "\nYa existe una sesión iniciada con: "
                                        + clienteActivo.getCorreo()
                        );
                    } else {
                        clienteActivo = iniciarSesion();
                    }
                    break;

                case 2:
                    productos = cargarProductos();
                    mostrarCatalogo(productos);
                    break;

                case 3:
                    if (clienteActivo == null) {
                        System.out.println(
                                "\nPrimero debe iniciar sesión."
                        );
                        break;
                    }

                    productos = cargarProductos();
                    agregarProducto(clienteActivo, productos);
                    break;

                case 4:
                    if (clienteActivo == null) {
                        System.out.println(
                                "\nPrimero debe iniciar sesión."
                        );
                    } else {
                        System.out.println("\n============= CARRITO =============");
                        System.out.println(clienteActivo.verCarrito());
                    }
                    break;

                case 5:
                    if (clienteActivo == null) {
                        System.out.println(
                                "\nPrimero debe iniciar sesión."
                        );
                        break;
                    }

                    confirmarCompra(clienteActivo);
                    break;

                case 6:
                    if (clienteActivo == null) {
                        System.out.println(
                                "\nNo existe una sesión iniciada."
                        );
                    } else {
                        System.out.println(
                                "\nSesión cerrada: "
                                        + clienteActivo.getCorreo()
                        );
                        clienteActivo = null;
                    }
                    break;

                case 7:
                    System.out.println(
                            "\nGracias por utilizar la Tienda Electrónica."
                    );
                    break;

                default:
                    System.out.println("\nOpción no válida.");
            }

        } while (opcion != 7);

        sc.close();
    }

    private static void mostrarMenu(Cliente cliente) {

        System.out.println("\n========================================");
        System.out.println("          TIENDA ELECTRÓNICA");
        System.out.println("========================================");

        if (cliente == null) {
            System.out.println("Sesión: NO INICIADA");
        } else {
            System.out.println("Sesión: " + cliente.getCorreo());
        }

        System.out.println("----------------------------------------");
        System.out.println("1. Iniciar sesión");
        System.out.println("2. Ver catálogo");
        System.out.println("3. Agregar al carrito");
        System.out.println("4. Ver carrito");
        System.out.println("5. Confirmar compra");
        System.out.println("6. Cerrar sesión");
        System.out.println("7. Salir");
        System.out.println("========================================");
    }

    private static Cliente iniciarSesion() {

        System.out.println("\n========= INICIAR SESIÓN =========");

        System.out.print("Correo     : ");
        String correo = sc.nextLine().trim();

        System.out.print("Contraseña : ");
        String contrasena = sc.nextLine();

        String sql = "SELECT id, correo, direccion, telefono "
                + "FROM Cliente "
                + "WHERE correo = ? AND contrasena = ?";

        try (
                Connection conexion = dbConecction.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)
        ) {
            ps.setString(1, correo);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Cliente cliente = new Cliente(
                            rs.getInt("id"),
                            rs.getString("correo"),
                            rs.getString("direccion"),
                            rs.getString("telefono")
                    );

                    System.out.println(
                            "\nInicio de sesión correcto."
                    );

                    System.out.println(
                            "Bienvenido: " + cliente.getCorreo()
                    );

                    return cliente;
                }
            }

            System.out.println(
                    "\nCorreo o contraseña incorrectos."
            );

        } catch (SQLException e) {
            System.out.println(
                    "\nError al iniciar sesión: " + e.getMessage()
            );
        }

        return null;
    }

    private static List<Producto> cargarProductos() {

        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT id, nombre, precio, stock "
                + "FROM Producto ORDER BY id";

        try (
                Connection conexion = dbConecction.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {

                productos.add(
                        new Producto(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getDouble("precio"),
                                rs.getInt("stock")
                        )
                );
            }

        } catch (SQLException e) {
            System.out.println(
                    "\nError al cargar el catálogo: "
                            + e.getMessage()
            );
        }

        return productos;
    }

    private static void mostrarCatalogo(
            List<Producto> productos
    ) {

        if (productos.isEmpty()) {
            System.out.println(
                    "\nNo existen productos disponibles."
            );
            return;
        }

        System.out.println("\n================ CATÁLOGO ================");

        for (int i = 0; i < productos.size(); i++) {
            System.out.printf(
                    "%2d. %s%n",
                    i + 1,
                    productos.get(i)
            );
        }

        System.out.println("==========================================");
    }

    private static void agregarProducto(
            Cliente cliente,
            List<Producto> productos
    ) {

        if (productos.isEmpty()) {
            System.out.println(
                    "\nNo existen productos registrados."
            );
            return;
        }

        mostrarCatalogo(productos);

        int numero = leerEntero(
                "\nSeleccione el número del producto: "
        );

        if (numero < 1 || numero > productos.size()) {
            System.out.println("\nProducto inválido.");
            return;
        }

        Producto producto = productos.get(numero - 1);

        if (producto.getStock() == 0) {
            System.out.println(
                    "\nEl producto no tiene stock."
            );
            return;
        }

        int cantidad = leerEntero("Cantidad: ");

        cliente.agregarAlCarrito(producto, cantidad);
    }

    private static void confirmarCompra(
            Cliente cliente
    ) {

        if (cliente.carritoVacio()) {
            System.out.println("\nEl carrito está vacío.");
            return;
        }

        System.out.println("\n============= CARRITO =============");
        System.out.println(cliente.verCarrito());

        System.out.print("¿Confirmar compra? (S/N): ");
        String respuesta = sc.nextLine();

        if (!respuesta.equalsIgnoreCase("S")) {
            System.out.println("\nCompra cancelada.");
            return;
        }

        Connection conexion = null;

        try {
            conexion = dbConecction.conectar();

            if (conexion == null) {
                System.out.println(
                        "\nNo se pudo conectar con MySQL."
                );
                return;
            }

            conexion.setAutoCommit(false);

            String sqlPedido =
                    "INSERT INTO Pedido "
                            + "(id_cliente, total, estado) "
                            + "VALUES (?, ?, 'REALIZADO')";

            int idPedido;

            try (
                    PreparedStatement psPedido =
                            conexion.prepareStatement(
                                    sqlPedido,
                                    Statement.RETURN_GENERATED_KEYS
                            )
            ) {
                psPedido.setInt(1, cliente.getId());
                psPedido.setDouble(
                        2,
                        cliente.getCarrito().calcularTotal()
                );

                psPedido.executeUpdate();

                try (ResultSet claves = psPedido.getGeneratedKeys()) {

                    if (!claves.next()) {
                        throw new SQLException(
                                "No se pudo obtener el ID del pedido."
                        );
                    }

                    idPedido = claves.getInt(1);
                }
            }

            String sqlStock =
                    "UPDATE Producto "
                            + "SET stock = stock - ? "
                            + "WHERE id = ? AND stock >= ?";

            String sqlDetalle =
                    "INSERT INTO DetallePedido "
                            + "(id_pedido, id_producto, cantidad, "
                            + "precio, subtotal) "
                            + "VALUES (?, ?, ?, ?, ?)";

            for (
                    DetalleCarrito detalle
                    : cliente.getCarrito().getDetalles()
            ) {

                try (
                        PreparedStatement psStock =
                                conexion.prepareStatement(sqlStock)
                ) {
                    psStock.setInt(1, detalle.getCantidad());
                    psStock.setInt(
                            2,
                            detalle.getProducto().getId()
                    );
                    psStock.setInt(3, detalle.getCantidad());

                    int filas = psStock.executeUpdate();

                    if (filas == 0) {
                        throw new SQLException(
                                "Stock insuficiente para: "
                                        + detalle.getProducto().getNombre()
                        );
                    }
                }

                try (
                        PreparedStatement psDetalle =
                                conexion.prepareStatement(sqlDetalle)
                ) {
                    psDetalle.setInt(1, idPedido);
                    psDetalle.setInt(
                            2,
                            detalle.getProducto().getId()
                    );
                    psDetalle.setInt(
                            3,
                            detalle.getCantidad()
                    );
                    psDetalle.setDouble(
                            4,
                            detalle.getProducto().getPrecio()
                    );
                    psDetalle.setDouble(
                            5,
                            detalle.calcularSubtotal()
                    );

                    psDetalle.executeUpdate();
                }
            }

            conexion.commit();

            System.out.println("\n======================================");
            System.out.println("        COMPRA REALIZADA");
            System.out.println("======================================");
            System.out.println("N.º de pedido : " + idPedido);
            System.out.println("Cliente       : " + cliente.getCorreo());
            System.out.printf(
                    "Total pagado   : S/ %.2f%n",
                    cliente.getCarrito().calcularTotal()
            );
            System.out.println("Estado        : REALIZADO");
            System.out.println("======================================");

            cliente.getCarrito().vaciar();

        } catch (SQLException e) {

            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    System.out.println(
                            "Error al revertir: "
                                    + errorRollback.getMessage()
                    );
                }
            }

            System.out.println(
                    "\nNo se pudo realizar la compra: "
                            + e.getMessage()
            );

        } finally {

            if (conexion != null) {
                try {
                    conexion.setAutoCommit(true);
                    conexion.close();
                } catch (SQLException e) {
                    System.out.println(
                            "Error al cerrar la conexión: "
                                    + e.getMessage()
                    );
                }
            }
        }
    }

    private static int leerEntero(String mensaje) {

        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Ingrese un número entero válido."
                );
            }
        }
    }
}


// =====================================================
// CLASE PRODUCTO
// =====================================================
class Producto {

    private final int id;
    private final String nombre;
    private final double precio;
    private final int stock;

    public Producto(
            int id,
            String nombre,
            double precio,
            int stock
    ) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    @Override
    public String toString() {
        return String.format(
                "%-35s | Precio: S/ %8.2f | Stock: %d",
                nombre,
                precio,
                stock
        );
    }
}


// =====================================================
// CLASE DETALLE DEL CARRITO
// =====================================================
class DetalleCarrito {

    private final Producto producto;
    private int cantidad;

    public DetalleCarrito(
            Producto producto,
            int cantidad
    ) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void aumentarCantidad(int cantidad) {
        this.cantidad += cantidad;
    }

    public double calcularSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {
        return String.format(
                "%s | Cantidad: %d | Subtotal: S/ %.2f",
                producto.getNombre(),
                cantidad,
                calcularSubtotal()
        );
    }
}


// =====================================================
// CLASE CARRITO
// =====================================================
class Carrito {

    private final List<DetalleCarrito> detalles;

    public Carrito() {
        detalles = new ArrayList<>();
    }

    public void agregarProducto(
            Producto producto,
            int cantidad
    ) {

        if (cantidad <= 0) {
            System.out.println(
                    "\nLa cantidad debe ser mayor que cero."
            );
            return;
        }

        DetalleCarrito encontrado =
                buscarProducto(producto.getId());

        int cantidadActual =
                encontrado == null
                        ? 0
                        : encontrado.getCantidad();

        if (cantidadActual + cantidad > producto.getStock()) {
            System.out.println(
                    "\nStock insuficiente. Disponible: "
                            + producto.getStock()
            );
            return;
        }

                if (encontrado == null) {

            detalles.add(
                    new DetalleCarrito(
                            producto,
                            cantidad
                    )
            );

        } else {

            encontrado.aumentarCantidad(cantidad);

        }

        System.out.println(
                "\nProducto agregado correctamente al carrito."
        );
    }


    private DetalleCarrito buscarProducto(int idProducto) {

        for (DetalleCarrito detalle : detalles) {

            if (detalle.getProducto().getId() == idProducto) {

                return detalle;

            }
        }

        return null;
    }


    public boolean estaVacio() {

        return detalles.isEmpty();

    }


    public List<DetalleCarrito> getDetalles() {

        return detalles;

    }


    public double calcularTotal() {

        double total = 0;

        for (DetalleCarrito detalle : detalles) {

            total += detalle.calcularSubtotal();

        }

        return total;

    }


    public void vaciar() {

        detalles.clear();

    }


    @Override
    public String toString() {

        if (detalles.isEmpty()) {

            return "El carrito está vacío.";

        }

        StringBuilder texto = new StringBuilder();

        for (DetalleCarrito detalle : detalles) {

            texto.append(detalle)
                 .append("\n");

        }

        texto.append("------------------------------\n");

        texto.append(
                String.format(
                        "TOTAL: S/ %.2f",
                        calcularTotal()
                )
        );


        return texto.toString();

    }

}
            
// =====================================================
// CLASE CLIENTE
// =====================================================
class Cliente {

    private final int id;
    private final String correo;
    private final String direccion;
    private final String telefono;
    private final Carrito carrito;

    public Cliente(
            int id,
            String correo,
            String direccion,
            String telefono
    ) {
        this.id = id;
        this.correo = correo;
        this.direccion = direccion;
        this.telefono = telefono;
        this.carrito = new Carrito();
            }

    public int getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public Carrito getCarrito() {
        return carrito;
    }


    public void agregarAlCarrito(
            Producto producto,
            int cantidad
    ) {

        carrito.agregarProducto(producto, cantidad);

    }


    public boolean carritoVacio() {

        return carrito.estaVacio();

    }


    public String verCarrito() {

        return carrito.toString();

    }

}
    

   