package cl.stickora.carta;

import cl.stickora.album.Album;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(
    name = "cartas_pokemon",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_carta_album_numero",
            columnNames = {"album_id", "numero"}
        )
    }
)
public class CartaPokemon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El numero de carta es obligatorio")
    @Size(max = 30, message = "El numero no puede superar 30 caracteres")
    @Column(nullable = false, length = 30)
    private String numero;

    @NotBlank(message = "El nombre de la carta es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotBlank(message = "El tipo Pokemon es obligatorio")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String tipo;

    @NotBlank(message = "La rareza es obligatoria")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String rareza;

    @Size(max = 120)
    @Column(length = 120)
    private String edicion;

    @Size(max = 500)
    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @NotNull(message = "La cantidad poseida es obligatoria")
    @Min(value = 0, message = "La cantidad poseida no puede ser negativa")
    @Column(name = "cantidad_poseida", nullable = false)
    private Integer cantidadPoseida = 0;

    @NotNull(message = "La carta debe pertenecer a un album")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    public CartaPokemon() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getRareza() { return rareza; }
    public void setRareza(String rareza) { this.rareza = rareza; }

    public String getEdicion() { return edicion; }
    public void setEdicion(String edicion) { this.edicion = edicion; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public Integer getCantidadPoseida() { return cantidadPoseida; }
    public void setCantidadPoseida(Integer cantidadPoseida) { this.cantidadPoseida = cantidadPoseida; }

    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
}