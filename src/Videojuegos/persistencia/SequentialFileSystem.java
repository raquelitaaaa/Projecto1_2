package Videojuegos.persistencia;
import Videojuegos.persistencia.SequentialFileSystem;
import Videojuegos.model1.Videojuego;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.*;
public class SequentialFileSystem extends PersistentSystem<Videojuego> implements FileSystem {
    private Path dataFile;
    private Path backupDir;
    private List<Videojuego> videoGames = new ArrayList<>();
    private final DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE;
    public SequentialFileSystem(String userId) throws PersistenceException {
        super("data/" + userId);
        initializeFileSystem(userId);
    }
    // El resto de tu código se mantiene igual...
    private void initializeFileSystem(String userId) throws PersistenceException {
        try {
            Path userDirectory = Paths.get("data", userId);
            if (!Files.exists(userDirectory)) {
                Files.createDirectories(userDirectory);
            }
            this.dataFile = userDirectory.resolve("videogames.csv");
            this.backupDir = userDirectory.resolve("backup");
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }            
            loadData();
        } catch (IOException e) {
            throw new PersistenceException("Error inicializando sistema de archivos", e);
        }
    }
    @Override
    public void save(Videojuego item) throws PersistenceException {
        if (item == null) {
            throw new PersistenceException("El videojuego no puede ser nulo");
        }       
        if (findById(item.getId()) != null) {
            throw new PersistenceException("Ya existe un videojuego con ID: " + item.getId());
        }        
        videoGames.add(item);
        saveToFile();
    }
    @Override
    public Videojuego findById(String id) throws PersistenceException {
        return videoGames.stream()
                .filter(v -> v.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    @Override
    public List<Videojuego> findAll() throws PersistenceException {
        return Collections.unmodifiableList(videoGames);
    }
    @Override
    public void update(Videojuego item) throws PersistenceException {
        if (item == null) {
            throw new PersistenceException("El videojuego no puede ser nulo");
        }       
        boolean found = false;
        for (int i = 0; i < videoGames.size(); i++) {
            if (videoGames.get(i).getId().equals(item.getId())) {
                videoGames.set(i, item);
                found = true;
                break;
            }
        }       
        if (!found) {
            throw new PersistenceException("Videojuego no encontrado: " + item.getId());
        }       
        saveToFile();
    }
    @Override
    public void delete(String id) throws PersistenceException {
        boolean removed = videoGames.removeIf(v -> v.getId().equals(id));
        if (!removed) {
            throw new PersistenceException("No existe videojuego con ID: " + id);
        }
        saveToFile();
    }
    @Override
    public void exportData(String exportPath) throws PersistenceException {
        Path dest = Paths.get(exportPath);
        try (BufferedWriter bw = Files.newBufferedWriter(dest)) {
            for (Videojuego vg : videoGames) {
                String line = String.join(";", 
                    escape(vg.getId()),
                    escape(vg.getTitle()),
                    escape(vg.getGenre()),
                    escape(vg.getCompany()),
                    vg.getReleaseDate().format(dtf),
                    String.valueOf(vg.getHoursPlayed()),
                    String.valueOf(vg.isFavorite())
                );
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("Error exportando datos: " + exportPath, e);
        }
    }
    @Override
    public void importData(String importPath) throws PersistenceException {
        Path src = Paths.get(importPath);
        if (!Files.exists(src)) {
            throw new PersistenceException("Archivo de importación no encontrado: " + importPath);
        }       
        try (BufferedReader br = Files.newBufferedReader(src)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;                
                String[] parts = line.split(";", -1);
                if (parts.length < 7) continue;              
                LocalDate date = parseDateFlexible(parts[4]);
                Videojuego vg = new Videojuego(parts[0], parts[1], parts[2], parts[3], date);
                vg.setHoursPlayed(Integer.parseInt(parts[5]));
                vg.setFavorite(Boolean.parseBoolean(parts[6]));
                
                if (findById(vg.getId()) != null) {
                    update(vg);
                } else {
                    videoGames.add(vg);
                }
            }
            saveToFile();
        } catch (IOException | DateTimeParseException | NumberFormatException e) {
            throw new PersistenceException("Error importando datos: " + importPath, e);
        }
    }
    @Override
    public void backup() throws PersistenceException {
        try {
            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path dest = backupDir.resolve("backup_" + timestamp + ".csv");
            exportData(dest.toString());
        } catch (Exception e) {
            throw new PersistenceException("Error creando backup", e);
        }
    }
    private void loadData() throws PersistenceException {
        videoGames.clear();
        if (!Files.exists(dataFile)) return;
        try (BufferedReader br = Files.newBufferedReader(dataFile)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";", -1);
                if (parts.length < 7) continue;
                LocalDate date = parseDateFlexible(parts[4]);
                Videojuego vg = new Videojuego(parts[0], parts[1], parts[2], parts[3], date);
                vg.setHoursPlayed(Integer.parseInt(parts[5]));
                vg.setFavorite(Boolean.parseBoolean(parts[6]));
                videoGames.add(vg);
            }
        } catch (IOException | DateTimeParseException | NumberFormatException e) {
            throw new PersistenceException("Error cargando datos", e);
        }
    }
    private void saveToFile() throws PersistenceException {
        try (BufferedWriter bw = Files.newBufferedWriter(dataFile, 
             StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Videojuego vg : videoGames) {
                String line = String.join(";",
                    escape(vg.getId()),
                    escape(vg.getTitle()),
                    escape(vg.getGenre()),
                    escape(vg.getCompany()),
                    vg.getReleaseDate().format(dtf),
                    String.valueOf(vg.getHoursPlayed()),
                    String.valueOf(vg.isFavorite())
                );
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("Error guardando datos", e);
        }
    }
    private String escape(String s) {
        return s == null ? "" : s.replace("\n", " ").replace(";", ",");
    }
    private LocalDate parseDateFlexible(String input) {
        if (input == null || input.trim().isEmpty()) {
            return LocalDate.of(1970, 1, 1);
        }
        input = input.trim();
        if (input.length() == 4) {
            return LocalDate.of(Integer.parseInt(input), 1, 1);
        } else {
            return LocalDate.parse(input, dtf);
        }
    }
}