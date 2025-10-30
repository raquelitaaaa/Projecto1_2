package Videojuegos.model1;

import java.time.LocalDate;

public class Videojuego {
    private String id;
    private String titulo;
    private String genero;
    private String compania; // corregido: sin ñ
    private LocalDate fechaLanzamiento;
    private int horasJugadas;
    private boolean favorito;

    // Constructor básico (empieza con 0 horas y no favorito)
    public Videojuego(String id, String titulo, String genero, String compania, LocalDate fechaLanzamiento) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.compania = compania;
        this.fechaLanzamiento = fechaLanzamiento;
        this.horasJugadas = 0;
        this.favorito = false;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return titulo; }
    public String getGenre() { return genero; }
    public String getCompany() { return compania; }
    public LocalDate getReleaseDate() { return fechaLanzamiento; }
    public int getHoursPlayed() { return horasJugadas; }
    public boolean isFavorite() { return favorito; }

    // Setters
    public void setTitle(String title) { this.titulo = title; }
    public void setGenre(String genre) { this.genero = genre; }
    public void setCompany(String company) { this.compania = company; }
    public void setReleaseDate(LocalDate releaseDate) { this.fechaLanzamiento = releaseDate; }

    public void setHoursPlayed(int hoursPlayed) {
        if (hoursPlayed < 0) {
            throw new IllegalArgumentException("Las horas jugadas no pueden ser negativas");
        }
        this.horasJugadas = hoursPlayed;
    }

    public void setFavorite(boolean favorite) { this.favorito = favorite; }

    @Override
    public String toString() {
        return id + " - " + titulo + " (" + genero + ") - " + compania +
               " | Fecha: " + fechaLanzamiento +
               " | Horas: " + horasJugadas +
               " | Favorito: " + (favorito ? "Sí" : "No");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Videojuego)) return false;
        Videojuego other = (Videojuego) obj;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}
