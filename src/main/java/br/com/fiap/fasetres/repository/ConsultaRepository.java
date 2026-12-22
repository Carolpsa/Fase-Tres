package br.com.fiap.fasetres.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.fiap.fasetres.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findByPacienteIdOrderByDataHora(Long pacienteId);

    List<Consulta> findByPacienteIdAndDataHoraAfterOrderByDataHora(Long pacienteId, LocalDateTime data);
}
