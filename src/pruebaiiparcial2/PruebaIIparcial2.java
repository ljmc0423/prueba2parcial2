/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package pruebaiiparcial2;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 *
 * @author ljmc2
 */
public class PruebaIIparcial2 {

    private static final String ARCHIVO_TAREAS = "tareas.txt";
    private static final String PENDIENTE = "[ ] ";
    private static final String COMPLETADA = "[✓] ";

    public static void main(String[] args) {
        PruebaIIparcial2 gestor = new PruebaIIparcial2();
        Scanner lea = new Scanner(System.in).useDelimiter("\n");
        int opcion = 0;

        do {
            System.out.println("\nGESTOR DE TAREAS");
            System.out.println("1. Agregar tarea");
            System.out.println("2. Mostrar tareas");
            System.out.println("3. Completar tarea");
            System.out.println("4. Salir");
            System.out.print("Selecciona una opción: ");
            opcion = Integer.parseInt(lea.nextLine().trim());

            switch (opcion) {
                case 1:
                    gestor.agregarTarea(lea);
                    break;
                case 2:
                    gestor.mostrarTareas();
                    break;
                case 3:
                    gestor.completarTarea(lea);
                    break;
                case 4:
                    System.out.println("\nPrograma finalizado.");
                    break;
            }

        } while (opcion != 4);

    }

    String leerArchivo(File file) throws IOException {
        FileReader fr = new FileReader(file);
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = fr.read()) != -1) {//read devuelve -1 al finalizar archivo
            sb.append((char) c);
        }
        fr.close();
        return sb.toString();
    }

    private void agregarTarea(Scanner lea) {
        System.out.print("Ingresa la nueva tarea: ");
        String nueva = lea.nextLine();

        try (FileWriter fw = new FileWriter(ARCHIVO_TAREAS, true)) {
            fw.write(PENDIENTE + nueva + "\n");
            System.out.println("\n✓ Tarea agregada: " + nueva);
        } catch (IOException e) {
            System.out.println("Error al agregar tarea: " + e.getMessage());
        }
    }

    public void mostrarTareas() {
        System.out.println("\nLISTA DE TAREAS");

        File file = new File(ARCHIVO_TAREAS);

        if (!file.exists() || file.length() == 0) {
            System.out.println("No hay tareas registradas.");
            return;
        }

        try {
            String contenido = leerArchivo(file);
            String[] lineas = contenido.split("\n");
            int numero = 1;

            for (String linea : lineas) {
                linea = linea.trim();
                if (!linea.isEmpty()) {
                    System.out.println(numero + ". " + linea);
                    numero++;
                }
            }

            if (numero == 1) {
                System.out.println("No hay tareas registradas.");
            }

        } catch (IOException e) {
            System.out.println("Error al leer las tareas: " + e.getMessage());
        }
    }

    public void completarTarea(Scanner lea) {
        File file = new File(ARCHIVO_TAREAS);
        if (!file.exists() || file.length() == 0) {
            System.out.println("No hay tareas registradas.");
            return;
        }

        String contenido;
        try {
            contenido = leerArchivo(file);
        } catch (IOException e) {
            System.out.println("Error al leer las tareas: " + e.getMessage());
            return;
        }

        int totalTareas = 0;
        StringBuilder lineaActual = new StringBuilder();
        for (int i = 0; i < contenido.length(); i++) {
            char c = contenido.charAt(i);
            if (c == '\n') {
                if (!lineaActual.toString().trim().isEmpty()) {
                    totalTareas++;
                }
                lineaActual = new StringBuilder();
            } else {
                lineaActual.append(c);
            }
        }
        if (!lineaActual.toString().trim().isEmpty()) {
            totalTareas++;
        }

        if (totalTareas == 0) {
            System.out.println("No hay tareas registradas.");
            return;
        }

        System.out.print("Número de tarea a completar: ");
        int numero;
        try {
            numero = Integer.parseInt(lea.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Número inválido.");
            return;
        }

        if (numero < 1 || numero > totalTareas) {
            System.out.println("No existe la tarea #" + numero + ".");
            return;
        }

        //modificar línea específica
        StringBuilder nuevoContenido = new StringBuilder();
        String descripcionCompletada = "";
        int contador = 0;
        lineaActual = new StringBuilder();

        for (int i = 0; i < contenido.length(); i++) {
            char c = contenido.charAt(i);
            if (c == '\n') {
                String lineaLimpia = lineaActual.toString().trim();
                if (!lineaLimpia.isEmpty()) {
                    contador++;
                    if (contador == numero) {
                        if (lineaLimpia.startsWith(COMPLETADA)) {
                            System.out.println("La tarea #" + numero + " ya está completada.");
                            return;
                        }
                        descripcionCompletada = lineaLimpia.substring(PENDIENTE.length());
                        nuevoContenido.append(COMPLETADA).append(descripcionCompletada).append("\n");
                    } else {
                        nuevoContenido.append(lineaLimpia).append("\n");
                    }
                }
                lineaActual = new StringBuilder();
            } else {
                lineaActual.append(c);
            }
        }
        //si no termina en \n, última línea
        String lineaLimpia = lineaActual.toString().trim();
        if (!lineaLimpia.isEmpty()) {
            contador++;
            if (contador == numero) {
                descripcionCompletada = lineaLimpia.substring(PENDIENTE.length());
                nuevoContenido.append(COMPLETADA).append(descripcionCompletada).append("\n");
            } else {
                nuevoContenido.append(lineaLimpia).append("\n");
            }
        }

        try {
            FileWriter fw = new FileWriter(file, false); //sobreescribe
            fw.write(nuevoContenido.toString());
            fw.close();
            System.out.println("\n✓ Tarea #" + numero + " completada: " + descripcionCompletada);
        } catch (IOException e) {
            System.out.println("Error al actualizar las tareas: " + e.getMessage());
        }
    }

}
