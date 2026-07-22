package sistema_venta_electronico;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dbConecction {

    private static final String URL =
            "jdbc:mysql://localhost:3306/SistemaVentaElectronico"
            + "?useSSL=false&serverTimezone=UTC";

    private static final String USUARIO = "root";
    private static final String CONTRASENA = "Another123456789@";

    public static Connection conectar() {
        try {
            Connection conexion = DriverManager.getConnection(
                    URL, USUARIO, CONTRASENA
            );

            System.out.println("Conexión exitosa con MySQL");
            return conexion;

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return null;
        }
    }
    public static void main(String[] args) {
    Connection conexion = conectar();

    if (conexion != null) {
        System.out.println("PRUEBA CORRECTA: Java está conectado con MySQL");
    } else {
        System.out.println("PRUEBA FALLIDA: no se pudo conectar");
    }
}
}