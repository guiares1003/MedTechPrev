package br.com.medtechprev.api.repositories;

import br.com.medtechprev.api.models.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop20ByOrderByDataHoraDesc();

    List<AuditLog> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);
}
