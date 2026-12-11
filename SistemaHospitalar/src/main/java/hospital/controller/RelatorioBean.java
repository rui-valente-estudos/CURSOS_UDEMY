package hospital.controller;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import hospital.ejb.ConsultaService;
import hospital.model.Consulta;
import hospital.model.Paciente;

import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;

@Named
@RequestScoped
public class RelatorioBean {

    @EJB
    private ConsultaService consultaService;

    public void gerarPdfConsulta(Long consultaId) {
        Consulta c = consultaService.buscarPorId(consultaId);
        if (c == null) return;

        gerarPdf("Relatorio_Consulta_" + c.getId() + ".pdf", document -> {
            document.add(new Paragraph("HOSPITAL CENTRAL - COMPROVATIVO DE CONSULTA", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("ID da Consulta: " + c.getId()));
            document.add(new Paragraph("Paciente: " + c.getPaciente().getNome() + " (Utente: " + c.getPaciente().getNumeroUtente() + ")"));
            document.add(new Paragraph("Médico: " + c.getMedico().getNome() + " - " + c.getMedico().getEspecialidade()));
            document.add(new Paragraph("Data/Hora Início: " + c.getDataInicio()));
            document.add(new Paragraph("Estado: " + c.getEstado()));
            document.add(new Paragraph("Observações Clínicas: " + (c.getObservacoes() != null ? c.getObservacoes() : "N/A")));
        });
    }

    public void gerarPdfFichaPaciente(Long pacienteId) {
        Paciente p = consultaService.buscarPacientePorId(pacienteId);
        if (p == null) return;

        gerarPdf("Ficha_Paciente_" + p.getNumeroUtente() + ".pdf", document -> {
            document.add(new Paragraph("FICHA CLÍNICA DO PACIENTE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Nome Completo: " + p.getNome()));
            document.add(new Paragraph("Número de Utente: " + p.getNumeroUtente()));
            document.add(new Paragraph("Data de Nascimento: " + p.getDataNascimento()));
            document.add(new Paragraph("Contacto: " + p.getTelefone() + " | " + p.getEmail()));
            document.add(new Paragraph("Alergias: " + p.getAlergias(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.RED)));
            document.add(new Paragraph("Histórico Clínico: " + p.getHistoricoClinico()));
        });
    }

    private void gerarPdf(String nomeFicheiro, PdfContentWriter writer) {
        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();
        response.reset();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nomeFicheiro + "\"");

        try (OutputStream out = response.getOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            writer.write(document);
            document.close();
            fc.responseComplete();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF", e);
        }
    }

    @FunctionalInterface
    private interface PdfContentWriter {
        void write(Document doc) throws DocumentException;
    }
}
