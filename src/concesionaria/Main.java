package concesionaria;

import concesionaria.presentacion.Consola;

/**
 * Punto de entrada del programa
 */
public class Main {

    /**
     * Arma la consola y le pasa el control
     *
     * @param args argumentos de la linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        Consola consola = new Consola();
        consola.iniciar();
    }
}
