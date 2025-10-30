package Videojuegos.Application;
import Videojuegos.persistencia.SequentialFileSystem;
import Videojuegos.Application.Main;
import Videojuegos.model1.Videojuego;
import Videojuegos.persistencia.PersistenceException;

import java.util.List;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Identificador de usuario: ");
        String user = sc.nextLine().trim();
        if (user.isEmpty()) user = "defaultUser";

        SequentialFileSystem fs; // ✅ Ahora es tu interfaz
        try {
            fs = new SequentialFileSystem(user);
        } catch (PersistenceException e) {
            System.out.println("No se pudo inicializar sistema: " + e.getMessage());
            return;
        }
        // El resto del Main se mantiene igual...
        int opt;
        do {
            showMenu();
            String s = sc.nextLine();
            try {
                opt = Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                opt = -1;
            }
            try {
                switch (opt) {
                    case 1 -> listAll(fs);
                    case 2 -> addGame(fs, sc);
                    case 3 -> searchGame(fs, sc);
                    case 4 -> editGame(fs, sc);
                    case 5 -> deleteGame(fs, sc);
                    case 6 -> exportImport(fs, sc);
                    case 7 -> makeBackup(fs);
                    case 8 -> {
                        System.out.println("¡Hasta luego!");
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (PersistenceException pe) {
                System.out.println("Error: " + pe.getMessage());
            } catch (Exception e) {
                System.out.println("Error inesperado: " + e.getMessage());
            }
        } while (opt != 8);
        sc.close();
    }
    private static Object makeBackup(SequentialFileSystem fs) {
		// TODO Auto-generated method stub
		return null;
	}
	private static Object exportImport(SequentialFileSystem fs, Scanner sc) {
		// TODO Auto-generated method stub
		return null;
	}
	private static Object deleteGame(SequentialFileSystem fs, Scanner sc) {
		// TODO Auto-generated method stub
		return null;
	}
	private static Object editGame(SequentialFileSystem fs, Scanner sc) {
		// TODO Auto-generated method stub
		return null;
	}
	private static Object searchGame(SequentialFileSystem fs, Scanner sc) {
		// TODO Auto-generated method stub
		return null;
	}
	private static Object addGame(SequentialFileSystem fs, Scanner sc) {
		// TODO Auto-generated method stub
		return null;
	}
	// Los demás métodos se mantienen igual...
    private static void showMenu() {
        System.out.println("\n=== Menú de Videojuegos ===");
        System.out.println("1. Listar todos los videojuegos");
        System.out.println("2. Añadir un nuevo videojuego");
        System.out.println("3. Buscar videojuego por ID");
        System.out.println("4. Editar información de un videojuego");
        System.out.println("5. Eliminar un videojuego");
        System.out.println("6. Exportar/Importar lista");
        System.out.println("7. Crear copia de seguridad (backup)");
        System.out.println("8. Salir");
        System.out.print("Elige opción: ");
    }
    private static void listAll(SequentialFileSystem fs) throws PersistenceException {
        System.out.println("\n--- Lista de videojuegos ---");
        List<Videojuego> all = fs.findAll();
        if (all.isEmpty()) {
            System.out.println("No hay videojuegos registrados.");
        } else {
            all.forEach(System.out::println);
        }
    }
    // ... resto de métodos igual
}