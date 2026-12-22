package br.com.fiap.fasetres.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.fiap.fasetres.dto.EditarConsultaInput;
import br.com.fiap.fasetres.dto.NovaConsultaInput;
import br.com.fiap.fasetres.entity.Consulta;
import br.com.fiap.fasetres.entity.Usuario;
import br.com.fiap.fasetres.repository.ConsultaRepository;
import br.com.fiap.fasetres.repository.UsuarioRepository;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final UsuarioRepository usuarioRepository;

    public ConsultaService(ConsultaRepository consultaRepository, UsuarioRepository usuarioRepository) {
        this.consultaRepository = consultaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Consulta buscarPorId(Long id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Consulta não encontrada"));
    }

    public List<Consulta> listarPorPaciente(Long pacienteId, boolean apenasFuturas) {
        if (apenasFuturas) {
            return consultaRepository
                    .findByPacienteIdAndDataHoraAfterOrderByDataHora(pacienteId, LocalDateTime.now());
        }
        return consultaRepository.findByPacienteIdOrderByDataHora(pacienteId);
    }

    public List<Consulta> listarDoUsuarioLogado(String nome, boolean apenasFuturas) {
        Usuario paciente = usuarioRepository.findUsuarioByNome(nome)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        return listarPorPaciente(paciente.getId(), apenasFuturas);
    }

    public Consulta registrar(NovaConsultaInput input) {
        Consulta consulta = new Consulta();
        consulta.setPaciente(buscarUsuarioComRole(input.pacienteId(), "PACIENTE"));
        consulta.setMedico(buscarUsuarioComRole(input.medicoId(), "MEDICO"));
        consulta.setDataHora(converterDataFutura(input.dataHora()));
        consulta.setObservacao(input.observacao());
        return consultaRepository.save(consulta);
    }

    public Consulta editar(Long id, EditarConsultaInput input) {
        Consulta consulta = buscarPorId(id);
        
        if (input.dataHora() != null) {
            consulta.setDataHora(converterDataFutura(input.dataHora()));
        }
        if (input.observacao() != null) {
            consulta.setObservacao(input.observacao());
        }
        return consultaRepository.save(consulta);
    }

    private Usuario buscarUsuarioComRole(Long id, String role) {
        return usuarioRepository.findById(id)
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getNome().equals(role)))
                .orElseThrow(() -> new IllegalArgumentException("Não existe " + role + " com esse id"));
    }

    private LocalDateTime converterDataFutura(String texto) {
        LocalDateTime data;
        try {
            data = LocalDateTime.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida. Use o formato 2027-03-10T14:30");
        }
        if (data.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A consulta precisa ser em uma data futura");
        }
        return data;
    }
}