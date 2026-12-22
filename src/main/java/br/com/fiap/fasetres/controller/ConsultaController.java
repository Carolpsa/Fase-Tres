package br.com.fiap.fasetres.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import br.com.fiap.fasetres.dto.EditarConsultaInput;
import br.com.fiap.fasetres.dto.NovaConsultaInput;
import br.com.fiap.fasetres.entity.Consulta;
import br.com.fiap.fasetres.service.ConsultaService;

@Controller
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @QueryMapping
    @PreAuthorize("hasAnyRole('MEDICO', 'ENFERMEIRO')")
    public Consulta consultaPorId(@Argument Long id) {
        return consultaService.buscarPorId(id);
    }

    @QueryMapping
    @PreAuthorize("hasAnyRole('MEDICO', 'ENFERMEIRO')")
    public List<Consulta> consultasPorPaciente(@Argument Long pacienteId, @Argument boolean apenasFuturas) {
        return consultaService.listarPorPaciente(pacienteId, apenasFuturas);
    }

    @QueryMapping
    @PreAuthorize("hasRole('PACIENTE')")
    public List<Consulta> minhasConsultas(@Argument boolean apenasFuturas, Principal principal) {
        return consultaService.listarDoUsuarioLogado(principal.getName(), apenasFuturas);
    }

    @MutationMapping
    @PreAuthorize("hasAnyRole('MEDICO', 'ENFERMEIRO')")
    public Consulta registrarConsulta(@Argument NovaConsultaInput input) {
        return consultaService.registrar(input);
    }

    @MutationMapping
    @PreAuthorize("hasAnyRole('MEDICO', 'ENFERMEIRO')")
    public Consulta editarConsulta(@Argument Long id, @Argument EditarConsultaInput input) {
        return consultaService.editar(id, input);
    }
}