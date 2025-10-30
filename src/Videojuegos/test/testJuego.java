package Videojuegos.test;

import org.junit.Before;
import org.junit.Test;
import Videojuegos.model1.Videojuego;
import Videojuegos.persistencia.SequentialFileSystem;
import Videojuegos.persistencia.PersistenceException;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.Comparator;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;


public class testJuego {
    private Videojuego testGame;
    private static final String TEST_USER = "test_user";
    private Path testDir;

    @Before
    public void setUp() throws IOException {
        testGame = new Videojuego("1", "Minecraft", "Sandbox", "Mojang", LocalDate.of(2011, 11, 18));
        testDir = Paths.get("data", TEST_USER);

        // Limpiar carpeta de pruebas antes de cada test (incluyendo directorios vacíos)
        if (Files.exists(testDir)) {
            Files.walk(testDir)
                .sorted(Comparator.reverseOrder()) // primero archivos, luego carpetas
                .map(Path::toFile)
                .forEach(f -> {
                    if (!f.delete()) {
                        System.err.println("No se pudo borrar: " + f.getAbsolutePath());
                    }
                });
        }
    }

    @Test
    public void testCreateVideoGame() {
        assertEquals("Minecraft", testGame.getTitle());
        assertEquals("Sandbox", testGame.getGenre());
        assertEquals("Mojang", testGame.getCompany());
        assertEquals(LocalDate.of(2011, 11, 18), testGame.getReleaseDate());
        assertEquals(0, testGame.getHoursPlayed());
        assertFalse(testGame.isFavorite());
    }

    @Test
    public void testSettersAndGetters() {
        testGame.setTitle("New Title");
        testGame.setGenre("Adventure");
        testGame.setHoursPlayed(50);
        testGame.setFavorite(true);

        assertEquals("New Title", testGame.getTitle());
        assertEquals("Adventure", testGame.getGenre());
        assertEquals(50, testGame.getHoursPlayed());
        assertTrue(testGame.isFavorite());
    }

    @Test
    public void testToString() {
        String result = testGame.toString();
        assertTrue(result.contains("Minecraft"));
        assertTrue(result.contains("Mojang"));
    }

    @Test
    public void testNegativeHours() {
        assertThrows(IllegalArgumentException.class, () -> testGame.setHoursPlayed(-5));
    }
    @Test
    public void testSaveAndFindVideoGame() throws PersistenceException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        Videojuego found = fs.findById("1");
        assertNotNull(found);
        assertEquals("Minecraft", found.getTitle());
    }

    @Test
    public void testDuplicateIdThrowsException() throws PersistenceException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        Videojuego duplicate = new Videojuego("1", "Duplicate", "Genre", "Company", LocalDate.now());
        assertThrows(PersistenceException.class, () -> fs.save(duplicate));
    }

    @Test
    public void testUpdateVideoGame() throws PersistenceException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        testGame.setHoursPlayed(100);
        testGame.setFavorite(true);
        fs.update(testGame);

        Videojuego updated = fs.findById("1");
        assertEquals(100, updated.getHoursPlayed());
        assertTrue(updated.isFavorite());
    }

    @Test
    public void testDeleteVideoGame() throws PersistenceException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        fs.delete("1");
        Videojuego deleted = fs.findById("1");
        assertNull(deleted);
    }

    @Test
    public void testFindAllVideoGames() throws PersistenceException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        Videojuego game2 = new Videojuego("2", "Game2", "Action", "Co", LocalDate.now());
        fs.save(game2);

        assertEquals(2, fs.findAll().size());
    }

    @Test
    public void testBackupCreatesFile() throws PersistenceException, IOException {
        SequentialFileSystem fs = new SequentialFileSystem(TEST_USER);
        fs.save(testGame);

        fs.backup();

        Path backupDir = Paths.get("data", TEST_USER, "backup");
        assertTrue(Files.exists(backupDir));
        assertTrue(Files.list(backupDir).findAny().isPresent());
    }
}