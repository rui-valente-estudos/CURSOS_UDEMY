package hospital.ejb;


import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import hospital.model.Consulta;
import hospital.model.Paciente;

import javax.ejb.Stateless;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

@Stateless
public class RelatorioBean {

    private void adicionarCabecalhoInstitucional(Document doc, String tituloRelatorio) throws DocumentException {
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{70f, 30f});

        Font fontHospital = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(0, 75, 135));
        Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);

        PdfPCell cellEsq = new PdfPCell();
        cellEsq.setBorder(Rectangle.BOTTOM);
        cellEsq.setBorderColor(new Color(0, 75, 135));
        cellEsq.setPaddingBottom(8);
        cellEsq.addElement(new Paragraph("HOSPITAL CENTRAL DE LISBOA - UNIDADE CLÍNICA", fontHospital));
        cellEsq.addElement(new Paragraph("Av. da Saúde, nº 100, Lisboa | NIF: 500 123 456 | Tel: +351 210 000 000", fontSub));

        PdfPCell cellDir = new PdfPCell();
        cellDir.setBorder(Rectangle.BOTTOM);
        cellDir.setBorderColor(new Color(0, 75, 135));
        cellDir.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellDir.setPaddingBottom(8);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        cellDir.addElement(new Paragraph("Emissão: " + sdf.format(new Date()), fontSub));
        cellDir.addElement(new Paragraph("Documento Oficial", fontSub));

        headerTable.addCell(cellEsq);
        headerTable.addCell(cellDir);
        doc.add(headerTable);

        Paragraph titulo = new Paragraph("\n" + tituloRelatorio + "\n\n",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.BLACK));
        titulo.setAlignment(Element.ALIGN_CENTER);
        doc.add(titulo);
    }

    private void adicionarLinhaTabela(PdfPTable table, String chave, String valor) {
        Font fontKey = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
        Font fontVal = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);

        PdfPCell c1 = new PdfPCell(new Phrase(chave, fontKey));
        c1.setBackgroundColor(new Color(240, 245, 250));
        c1.setPadding(6);

        PdfPCell c2 = new PdfPCell(new Phrase(valor != null ? valor : "N/A", fontVal));
        c2.setPadding(6);

        table.addCell(c1);
        table.addCell(c2);
    }

    public byte[] gerarPdfConsulta(Consulta c) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        adicionarCabecalhoInstitucional(doc, "RELATÓRIO CLÍNICO DE CONSULTA MÉDICA");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{35f, 65f});

        adicionarLinhaTabela(table, "Código da Consulta:", "#" + c.getId());
        adicionarLinhaTabela(table, "Data / Horário:", sdf.format(c.getDataInicio()) + " às " + sdf.format(c.getDataFim()));
        adicionarLinhaTabela(table, "Estado:", c.getEstado().toString());
        adicionarLinhaTabela(table, "Paciente:", c.getPaciente().getNome() + " (Utente: " + c.getPaciente().getNumeroUtente() + ")");
        adicionarLinhaTabela(table, "Médico Especialista:", c.getMedico().getNome() + " - " + c.getMedico().getEspecialidade());
     //   adicionarLinhaTabela(table, "Enfermeiro Triagem:", c.getEnfermeiroTriagem() != null ? c.getEnfermeiroTriagem().getNome() : "Não atribuído");
        adicionarLinhaTabela(table, "Motivo da Consulta:", c.getMotivo());
        adicionarLinhaTabela(table, "Observações Clínicas:", c.getObservacoes());

        doc.add(table);
        doc.close();
        return baos.toByteArray();
    }

    public byte[] gerarFichaPacientePdf(Paciente p) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        adicionarCabecalhoInstitucional(doc, "FICHA INDIVIDUAL DE IDENTIFICAÇÃO E HISTÓRICO DO PACIENTE");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{35f, 65f});

        adicionarLinhaTabela(table, "Nome Completo:", p.getNome());
        adicionarLinhaTabela(table, "Nº Utente SNS:", p.getNumeroUtente());
        adicionarLinhaTabela(table, "NIF:", p.getNumeroUtente());
        adicionarLinhaTabela(table, "Data de Nascimento:", sdf.format(p.getDataNascimento()));
        adicionarLinhaTabela(table, "Telefone:", p.getTelefone());
        adicionarLinhaTabela(table, "Email:", p.getEmail());
        adicionarLinhaTabela(table, "Histórico Clínico:", p.getHistoricoClinico());

        doc.add(table);
        doc.close();
        return baos.toByteArray();
    }
}
