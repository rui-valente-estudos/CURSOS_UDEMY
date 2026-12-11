package hospital.controller;

import hospital.ejb.ConsultaService;
import hospital.model.Consulta;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class DashboardBean implements Serializable {

    private static final long serialVersionUID = 8058524648491388677L;

	@EJB
    private ConsultaService consultaService;

    private List<Consulta> consultasHoje;
    private long totalPacientes;
    private long totalMedicos;

    @PostConstruct
    public void init() {
        try {
            LocalDate hoje = LocalDate.now();
            List<Consulta> todas = consultaService.listarTodas();

            consultasHoje = todas.stream()
                .filter(c -> c.getDataInicio() != null && c.getDataInicio().toInstant()
                              .atZone(ZoneId.systemDefault())
                              .toLocalDate()
                              .equals(hoje))
                .collect(Collectors.toList());

            totalPacientes = consultaService.listarPacientes().size();
            totalMedicos = consultaService.listarMedicos().size();
        } catch (Exception e) {
            e.printStackTrace();
            consultasHoje = java.util.Collections.emptyList();
        }
    }

    // Getters
    public List<Consulta> getConsultasHoje() { return consultasHoje; }
    public int getTotalConsultasHoje() { return consultasHoje != null ? consultasHoje.size() : 0; }
    public long getTotalPacientes() { return totalPacientes; }
    public long getTotalMedicos() { return totalMedicos; }
}
