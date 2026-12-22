package br.com.fiap.fasetres.dto;

public record NovaConsultaInput(
    
    Long pacienteId, 
    
    Long medicoId, 
    
    String dataHora, 
    
    String observacao) {

}
