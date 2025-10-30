package Videojuegos.persistencia;

import java.util.List;

public abstract class PersistentSystem<T> {
    protected String basePath;
    
    public PersistentSystem(String basePath) {
        this.basePath = basePath;
    }
    
    // 
    public abstract void save(T item) throws PersistenceException;
    public abstract T findById(String id) throws PersistenceException;
    public abstract List<T> findAll() throws PersistenceException;
    public abstract void update(T item) throws PersistenceException;
    public abstract void delete(String id) throws PersistenceException;
    
    // operaciones adicionales
    public abstract void exportData(String exportPath) throws PersistenceException;
    public abstract void importData(String importPath) throws PersistenceException;
    public abstract void backup() throws PersistenceException;
}