package pt.concessionario.web;


import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.bar.BarChartOptions;
import org.primefaces.model.charts.optionconfig.title.Title;
import org.primefaces.model.charts.pie.PieChartDataSet;
import org.primefaces.model.charts.pie.PieChartModel;
import pt.concessionario.model.*;
import pt.concessionario.service.EncomendaService;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
public class VendaBean implements Serializable {

    private static final long serialVersionUID = 7641739660974161146L;

    @EJB
    private EncomendaService encomendaService;

    @Inject
    private AuthBean authBean;

    private List<Carro> carros;
    private List<Cliente> clientes;
    private List<Encomenda> encomendas;
    private List<Encomenda> relatorioVendas;

    private Carro novoCarro = new Carro();
    private Cliente novoCliente = new Cliente();
    private Long carroSelecionadoId;
    private Long clienteSelecionadoId;

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String filtroEstado = "TODOS";

    private BarChartModel graficoMarcas;
    private PieChartModel graficoVendedores;

    @PostConstruct
    public void init() {
        carregarDados();
    }

    public void carregarDados() {
        carros = encomendaService.listarCarros();
        clientes = encomendaService.listarClientes();
        encomendas = encomendaService.listarEncomendas();

        // Usa o AuthBean em vez de req.isUserInRole("VENDEDOR")
        if (authBean != null && authBean.isVendedor()) {
            relatorioVendas = encomendaService.gerarRelatorioVendas(null, null, "TODOS");
            construirGraficos();
        }
    }

    private void construirGraficos() {
        // 1. Gráfico de Barras: Faturação por Marca (€)
        graficoMarcas = new BarChartModel();
        ChartData dataBar = new ChartData();
        BarChartDataSet barDataSet = new BarChartDataSet();
        barDataSet.setLabel("Faturação Total (€)");

        List<Number> valoresMarca = new ArrayList<>();
        List<String> labelsMarca = new ArrayList<>();
        for (Object[] row : encomendaService.obterVendasPorMarca()) {
            labelsMarca.add((String) row[0]);
            valoresMarca.add((Number) row[1]);
        }

        barDataSet.setData(valoresMarca);
        barDataSet.setBackgroundColor(Arrays.asList(
                "rgba(54, 162, 235, 0.7)", "rgba(75, 192, 192, 0.7)",
                "rgba(255, 159, 64, 0.7)", "rgba(153, 102, 255, 0.7)", "rgba(255, 99, 132, 0.7)"));
        dataBar.addChartDataSet(barDataSet);
        dataBar.setLabels(labelsMarca);
        graficoMarcas.setData(dataBar);

        BarChartOptions options = new BarChartOptions();
        Title title = new Title();
        title.setDisplay(true);
        title.setText("Volume de Vendas por Marca (€)");
        options.setTitle(title);
        graficoMarcas.setOptions(options);

        // 2. Gráfico Circular: Encomendas por Vendedor
        graficoVendedores = new PieChartModel();
        ChartData dataPie = new ChartData();
        PieChartDataSet pieDataSet = new PieChartDataSet();

        List<Number> valoresVend = new ArrayList<>();
        List<String> labelsVend = new ArrayList<>();
        for (Object[] row : encomendaService.obterVendasPorVendedor()) {
            labelsVend.add((String) row[0]);
            valoresVend.add((Number) row[1]);
        }

        pieDataSet.setData(valoresVend);
        pieDataSet.setBackgroundColor(Arrays.asList("#36A2EB", "#FF6384", "#FFCE56", "#4BC0C0"));
        dataPie.addChartDataSet(pieDataSet);
        dataPie.setLabels(labelsVend);
        graficoVendedores.setData(dataPie);
    }

    public void filtrarRelatorio() {
        LocalDateTime inicio = (dataInicio != null) ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = (dataFim != null) ? dataFim.atTime(23, 59, 59) : null;
        relatorioVendas = encomendaService.gerarRelatorioVendas(inicio, fim, filtroEstado);
    }

    public BigDecimal getTotalFaturadoRelatorio() {
        if (relatorioVendas == null) return BigDecimal.ZERO;
        return relatorioVendas.stream()
                .filter(e -> !"CANCELADA".equals(e.getEstado()))
                .map(Encomenda::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void adicionarCarro() {
        encomendaService.guardarCarro(novoCarro);
        novoCarro = new Carro();
        carregarDados();
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Viatura adicionada."));
    }

    public void adicionarCliente() {
        try {
            encomendaService.guardarCliente(novoCliente);
            novoCliente = new Cliente();
            carregarDados();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Cliente registado."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Email ou NIF duplicado."));
        }
    }

    public void efetuarEncomenda() {
        try {
            // Passa também o username do utilizador autenticado se o seu EncomendaService o aceitar
            encomendaService.registarEncomenda(carroSelecionadoId, clienteSelecionadoId);
            carroSelecionadoId = null;
            clienteSelecionadoId = null;
            carregarDados();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Encomenda registada e enviada para JMS e Kafka!"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage()));
        }
    }

    public String logout() {
        return authBean.logout();
    }

    // Getters e Setters
    public List<Carro> getCarros() { return carros; }
    public List<Cliente> getClientes() { return clientes; }
    public List<Encomenda> getEncomendas() { return encomendas; }
    public List<Encomenda> getRelatorioVendas() { return relatorioVendas; }
    public Carro getNovoCarro() { return novoCarro; }
    public void setNovoCarro(Carro novoCarro) { this.novoCarro = novoCarro; }
    public Cliente getNovoCliente() { return novoCliente; }
    public void setNovoCliente(Cliente novoCliente) { this.novoCliente = novoCliente; }
    public Long getCarroSelecionadoId() { return carroSelecionadoId; }
    public void setCarroSelecionadoId(Long carroSelecionadoId) { this.carroSelecionadoId = carroSelecionadoId; }
    public Long getClienteSelecionadoId() { return clienteSelecionadoId; }
    public void setClienteSelecionadoId(Long clienteSelecionadoId) { this.clienteSelecionadoId = clienteSelecionadoId; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public String getFiltroEstado() { return filtroEstado; }
    public void setFiltroEstado(String filtroEstado) { this.filtroEstado = filtroEstado; }

    public BarChartModel getGraficoMarcas() {
        if (graficoMarcas == null) construirGraficos();
        return graficoMarcas;
    }

    public PieChartModel getGraficoVendedores() {
        if (graficoVendedores == null) construirGraficos();
        return graficoVendedores;
    }
}
