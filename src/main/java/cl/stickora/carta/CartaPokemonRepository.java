package cl.stickora.carta;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartaPokemonRepository extends JpaRepository<CartaPokemon, Long> {

    List<CartaPokemon> findByAlbumId(Long albumId);

    List<CartaPokemon> findByAlbumIdAndCantidadPoseida(Long albumId, Integer cantidad);

    List<CartaPokemon> findByAlbumIdAndCantidadPoseidaGreaterThan(
            Long albumId, Integer cantidad);

    boolean existsByAlbumIdAndNumeroIgnoreCase(Long albumId, String numero);

    long countByAlbumId(Long albumId);
}