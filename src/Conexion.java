import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

    private static final String URL_SERVER = "jdbc:mysql://localhost:3306/";
    private static final String URL_DB = "jdbc:mysql://localhost:3306/tienda_db";
    private static final String USER = "root"; 
    private static final String PASSWORD = ""; 

    public static Connection conectar() {
        Connection con = null;
        try {
            // 1. Se conecta al servidor y crea la base de datos si no existe
            Connection tempConn = DriverManager.getConnection(URL_SERVER, USER, PASSWORD);
            Statement stmt = tempConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS tienda_db;");
            stmt.close();
            tempConn.close();

            // 2. Se conecta a la base de datos y crea la tabla si no existe
            con = DriverManager.getConnection(URL_DB, USER, PASSWORD);
            Statement stmtTable = con.createStatement();
            stmtTable.executeUpdate(
                "CREATE TABLE IF NOT EXISTS productos (" +
                "codigo_barra VARCHAR(50) PRIMARY KEY, " +
                "nombre VARCHAR(100) NOT NULL, " +
                "precio DECIMAL(10,2) NOT NULL, " +
                "stock INT NOT NULL DEFAULT 0);"
            );
            stmtTable.close();

            return con;
        } catch (SQLException e) {
            System.out.println("Error conexión: " + e.getMessage());
            return null;
        }
    }
}