package Videojuegos.persistencia;
import Videojuegos.model1.Videojuego;
import java.util.List;
public interface FileSystem {
    // Mismos métodos que PersistentSystem
    void save(Videojuego game) throws PersistenceException;
    void update(Videojuego game) throws PersistenceException;
    void delete(String id) throws PersistenceException;
    Videojuego findById(String id) throws PersistenceException;
    List<Videojuego> findAll() throws PersistenceException;
    
    void exportData(String path) throws PersistenceException;
    void importData(String path) throws PersistenceException;
    void backup() throws PersistenceException;
}