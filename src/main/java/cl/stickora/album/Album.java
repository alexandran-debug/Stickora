package cl.stickora.album;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import cl.stickora.carta.CartaPokemon;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "albumes")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del album es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nombre;

    @Size(max = 1000, message = "La descripcion no puede superar 1000 caracteres")
    @Column(length = 1000)
    private String descripcion;

    @Size(max = 120, message = "La editorial no puede superar 120 caracteres")
    @Column(length = 120)
    private String editorial;

    @NotNull(message = "La fecha de lanzamiento es obligatoria")
    @Column(name = "fecha_lanzamiento", nullable = false)
    private LocalDate fechaLanzamiento;

    @Size(max = 500)
    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CartaPokemon> cartas = new ArrayList<>();

    public Album() {
    }

    public void agregarCarta(CartaPokemon carta) {
        cartas.add(carta);
        carta.setAlbum(this);
    }

    public void eliminarCarta(CartaPokemon carta) {
        cartas.remove(carta);
        carta.setAlbum(null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public LocalDate getFechaLanzamiento() { return fechaLanzamiento; }
    public void setFechaLanzamiento(LocalDate fechaLanzamiento) { this.fechaLanzamiento = fechaLanzamiento; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public List<CartaPokemon> getCartas() { return cartas; }
    public void setCartas(List<CartaPokemon> cartas) { this.cartas = cartas; }
}