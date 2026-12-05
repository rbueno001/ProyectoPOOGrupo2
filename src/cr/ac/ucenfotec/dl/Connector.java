package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.utils.Utils;

public class Connector {
    // La clase Connector establece el enlace entre las credenciales de acceso a la base de datos,
    // almacenadas en un archivo leído por la clase Utils, y la clase DBAccess que utiliza dichas
    // credenciales para iniciar la conexión con la base de datos.

    // Atributos
    private static DBAccess connection = null;

    // Métodos
    // Rutina para tomar la información de acceso a la base de datos mediante la clase Utils y
    // pasársela al constructor de la clase DBAccess, el cual genera una instancia de dicha clase
    // que no es más que la conexión misma a la base de datos, y retorna el objeto DBAccess construido.
    public static DBAccess getConnection() throws Exception {
        String[] infoAccesoBD = Utils.getProperties();
        String direccion = infoAccesoBD[0] + "//" + infoAccesoBD[1] + "/" + infoAccesoBD[2];
        String usuario = infoAccesoBD[3];
        String contrasenia = infoAccesoBD[4];
        if (connection == null) {
            connection = new DBAccess(direccion, usuario, contrasenia);
        }
        return connection;
    }

    public static java.sql.Connection abrirConexion() throws Exception {
        String[] datos = Utils.getProperties();
        String direccion = datos[0] + "//" + datos[1] + "/" + datos[2];
        return java.sql.DriverManager.getConnection(direccion, datos[3], datos[4]);
    }
}