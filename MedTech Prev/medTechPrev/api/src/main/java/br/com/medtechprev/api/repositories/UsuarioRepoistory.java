package br.com.medtechprev.api.repositories;

import br.com.medtechprev.api.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface UsuarioRepoistory extends JpaRepository<Usuario, Long>{

    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByMatricula(String matricula);
    Optional<Usuario> findByEmailOrMatricula(String email, String matricula);

    boolean existsByEmail(String email);
    boolean existsByMatricula(String matricula);

}
