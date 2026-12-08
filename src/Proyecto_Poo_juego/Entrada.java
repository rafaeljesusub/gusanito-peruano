package Proyecto_Poo_juego;
import java.util.Scanner;

/**
 * Todo lo que se lee del teclado pasa por aqui, con validaciones.
 * Asi el resto del juego no se preocupa por datos mal escritos.
 */
public class Entrada {

    private final Scanner scanner = new Scanner(System.in);

    public String leerLinea(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    public int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String texto = leerLinea(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("Elige un numero entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Eso no es un numero valido.");
            }
        }
    }

    public String leerNombre() {
        while (true) {
            String nombre = leerLinea("Tu nombre (max. 15 letras): ");
            if (nombre.isEmpty()) {
                System.out.println("El nombre no puede estar vacio.");
            } else if (nombre.length() > 15) {
                System.out.println("Muy largo, maximo 15 caracteres.");
            } else {
                return nombre;
            }
        }
    }
}