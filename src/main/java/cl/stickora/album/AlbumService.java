package cl.stickora.album;

import cl.stickora.auditoria.AuditoriaService;
import cl.stickora.comun.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class AlbumService {

    private final AlbumRepository repository;
    private final AuditoriaService auditoria;

    public AlbumService(AlbumRepository repository, AuditoriaService auditoria) {
        this.repository = repository;
        this.auditoria = auditoria;
    }

    public List<AlbumResponse> listar() {
        return repository.findAll().stream().map(this::convertir).toList();
    }

    public AlbumResponse obtener(Long id) {
        return convertir(buscar(id));
    }

    public AlbumResponse crear(AlbumRequest request) {
        if (repository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe un álbum con ese nombre.");
        }

        Album album = new Album();
        aplicar(album, request);
        Album guardado = repository.save(album);
        auditoria.registrar("CREAR", "ALBUM", guardado.getId(),
            "Se creó el álbum: " + guardado.getNombre());
        return convertir(guardado);
    }

    public AlbumResponse actualizar(Long id, AlbumRequest request) {
        Album album = buscar(id);

        boolean nombreDuplicado = repository.existsByNombreIgnoreCase(request.nombre().trim())
            && !album.getNombre().equalsIgnoreCase(request.nombre().trim());

        if (nombreDuplicado) {
            throw new IllegalArgumentException("Ya existe otro álbum con ese nombre.");
        }

        aplicar(album, request);
        Album actualizado = repository.save(album);
        auditoria.registrar("ACTUALIZAR", "ALBUM", id,
            "Se actualizaron los datos del álbum: " + actualizado.getNombre());
        return convertir(actualizado);
    }

    public void eliminar(Long id) {
        Album album = buscar(id);
        String nombre = album.getNombre();
        repository.delete(album);
        auditoria.registrar("ELIMINAR", "ALBUM", id,
            "Se eliminó el álbum: " + nombre);
    }

    public Album buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el álbum con ID " + id));
    }

    private void aplicar(Album album, AlbumRequest request) {
        album.setNombre(request.nombre().trim());
        album.setDescripcion(request.descripcion());
        album.setEditorial(request.editorial());
        album.setFechaLanzamiento(request.fechaLanzamiento());
        album.setImagenUrl(request.imagenUrl());
    }

    private AlbumResponse convertir(Album album) {
        return new AlbumResponse(
            album.getId(), album.getNombre(), album.getDescripcion(),
            album.getEditorial(), album.getFechaLanzamiento(), album.getImagenUrl()
        );
    }
}