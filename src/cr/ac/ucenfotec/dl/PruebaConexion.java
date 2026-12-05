package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.dl.daos.DAOUsuario;

public class PruebaConexion {
    public static void main(String[] args) throws Exception {
        DAOUsuario daoUsuario = new DAOUsuario();
        boolean existe = daoUsuario.existePorCedula("123456789");

        System.out.println("¿Existe la cédula de prueba? " + existe);
    }
}