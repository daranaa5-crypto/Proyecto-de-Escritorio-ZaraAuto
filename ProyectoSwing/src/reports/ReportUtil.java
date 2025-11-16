/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : PARA GENERAR LOS REPORTES O INFORMES AL CLIENTE EN PDF


*/
package reports;

import java.io.FileOutputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import ConexionBD.ConexionBD;

public class ReportUtil {

    // Datos del negocio
    private static final String NEGOCIO_NOMBRE = "ZARAAUTO - Taller Mecánico";
    private static final String NEGOCIO_NIT    = "NIT: 7274728-6";
    private static final String NEGOCIO_DIR    = "2 avenida 3-04, Zaragoza Chimaltenango";
    private static final String NEGOCIO_TEL    = "Tel: 7834-2743";
    private static final String NEGOCIO_WEB    = "www.zaragozaautomotriz.com";

    public static String exportOrdenPorIdPDF(int idOrden) throws Exception {
        Connection cn = ConexionBD.getConexion();
        if (cn == null) throw new Exception("No hay conexión con la base de datos.");

        //  Ruta  donde se guardaN los PDF
        String carpetaDestino = "C:\\Users\\david\\OneDrive\\Escritorio\\proyectoSwing\\Ordenes en pdf";

        // Crear carpeta si no existe
        java.io.File dir = new java.io.File(carpetaDestino);
        if (!dir.exists()) dir.mkdirs();

        // Ruta final del archivo PDF
        String file = carpetaDestino + "\\Orden_" + idOrden + ".pdf";

        // Crear documento PDF
        Document doc = new Document(PageSize.A4, 50f, 50f, 50f, 50f);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();

        // Logo
        try {
            Image logo = null;
            URL url = ReportUtil.class.getResource("/resources/logozaraauto.png");
            if (url != null) logo = Image.getInstance(url);
            else logo = Image.getInstance("src/resources/logozaraauto.png");

            logo.scaleToFit(120f, 120f);
            logo.setAlignment(Element.ALIGN_LEFT);
            doc.add(logo);
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo cargar el logo: " + e.getMessage());
        }

       
        Font fTitulo  = new Font(Font.FontFamily.HELVETICA, 16f, Font.BOLD, new BaseColor(0, 50, 120));
        Font fNormal  = new Font(Font.FontFamily.HELVETICA, 10f, Font.NORMAL, BaseColor.BLACK);
        Font fNegrita = new Font(Font.FontFamily.HELVETICA, 12f, Font.BOLD, BaseColor.BLACK);
        Font fItalica = new Font(Font.FontFamily.HELVETICA, 10f, Font.ITALIC, BaseColor.DARK_GRAY);

       
        Paragraph empresa = new Paragraph(NEGOCIO_NOMBRE + "\n", fTitulo);
        empresa.setAlignment(Element.ALIGN_RIGHT);
        empresa.add(new Paragraph(NEGOCIO_NIT, fNormal));
        empresa.add(new Paragraph(NEGOCIO_DIR, fNormal));
        empresa.add(new Paragraph(NEGOCIO_TEL, fNormal));
        empresa.add(new Paragraph(NEGOCIO_WEB, fNormal));
        doc.add(empresa);

        doc.add(Chunk.NEWLINE);
        doc.add(new Paragraph("ORDEN DE SERVICIO #" + idOrden, fNegrita));
        doc.add(new Paragraph("Generado el: " + new java.util.Date(), fNormal));
        doc.add(Chunk.NEWLINE);

     
        PreparedStatement ps = cn.prepareStatement(
            "SELECT o.id, o.fecha, o.observaciones, " +
            "       c.nombre AS cliente, c.telefono, c.direccion, c.nit, " +
            "       v.placa, v.marca, v.modelo, v.anio " +
            "FROM orden o " +
            "JOIN vehiculo v ON o.id_vehiculo = v.id " +
            "JOIN cliente  c ON v.id_cliente = c.id " +
            "WHERE o.id = ?"
        );
        ps.setInt(1, idOrden);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100f);
            info.setSpacingBefore(10f);
            info.setWidths(new float[]{1.5f, 1.5f});

            PdfPCell c1 = new PdfPCell();
            c1.setBorder(Rectangle.NO_BORDER);
            c1.addElement(new Paragraph("Cliente: " + rs.getString("cliente"), fNormal));
            c1.addElement(new Paragraph("NIT: " + nv(rs.getString("nit")), fNormal));
            c1.addElement(new Paragraph("Teléfono: " + nv(rs.getString("telefono")), fNormal));
            c1.addElement(new Paragraph("Dirección: " + nv(rs.getString("direccion")), fNormal));

            PdfPCell c2 = new PdfPCell();
            c2.setBorder(Rectangle.NO_BORDER);
            c2.addElement(new Paragraph("Vehículo: " +
                    rs.getString("marca") + " " + rs.getString("modelo") +
                    " (" + rs.getInt("anio") + ")", fNormal));
            c2.addElement(new Paragraph("Placa: " + rs.getString("placa"), fNormal));
            c2.addElement(new Paragraph("Fecha: " + rs.getTimestamp("fecha"), fNormal));
            c2.addElement(new Paragraph("Estado: " + obtenerEstadoOrden(cn, idOrden), fNormal));

            info.addCell(c1);
            info.addCell(c2);
            doc.add(info);

            String obs = rs.getString("observaciones");
            if (obs != null && !obs.isBlank()) {
                doc.add(new Paragraph("Observaciones: " + obs, fNormal));
            }
        }

        doc.add(Chunk.NEWLINE);

        // Tabla de detalle
        PdfPTable tabla = new PdfPTable(5);
        tabla.setWidthPercentage(100f);
        tabla.setWidths(new float[]{1f, 3f, 1f, 1f, 1.2f});

        String[] headers = {"Tipo", "Descripción", "Cantidad", "Precio", "Importe"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h,
                    new Font(Font.FontFamily.HELVETICA, 10f, Font.BOLD, BaseColor.WHITE)));
            cell.setBackgroundColor(new BaseColor(0, 100, 180));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(cell);
        }

        PreparedStatement ps2 = cn.prepareStatement(
            "SELECT tipo, id_item, cantidad, precio, (cantidad*precio) AS importe " +
            "FROM orden_detalle WHERE id_orden = ?"
        );
        ps2.setInt(1, idOrden);
        ResultSet rs2 = ps2.executeQuery();

        double subtotal = 0.0;
        while (rs2.next()) {
            String tipo   = rs2.getString("tipo");
            int    idItem = rs2.getInt("id_item");
            int    cant   = rs2.getInt("cantidad");
            double precio = rs2.getDouble("precio");
            double imp    = rs2.getDouble("importe");
            subtotal += imp;

            String desc = obtenerDescripcionItem(cn, tipo, idItem);

            tabla.addCell(new Phrase(tipo, fNormal));
            tabla.addCell(new Phrase(desc, fNormal));
            tabla.addCell(new Phrase(String.valueOf(cant), fNormal));
            tabla.addCell(new Phrase("Q " + money(precio), fNormal));
            tabla.addCell(new Phrase("Q " + money(imp), fNormal));
        }

        doc.add(tabla);

        // Totales
        double iva = subtotal * 0.12;
        double total = subtotal + iva;

        doc.add(Chunk.NEWLINE);
        Paragraph tot = new Paragraph(
                "Subtotal: Q " + money(subtotal) + "\n" +
                "IVA (12%): Q " + money(iva) + "\n" +
                "TOTAL: Q " + money(total),
                fNegrita
        );
        tot.setAlignment(Element.ALIGN_RIGHT);
        doc.add(tot);

        // Pie de página
        doc.add(Chunk.NEWLINE);
        doc.add(new Paragraph("Firma del encargado: _______________________________", fNormal));
        doc.add(Chunk.NEWLINE);
        doc.add(new Paragraph("Gracias por su preferencia", fItalica));

        doc.close();
        cn.close();

        // Abre automáticamente el PDF generado
        try {
            java.awt.Desktop.getDesktop().open(new java.io.File(file));
        } catch (Exception ignore) {}

        return new java.io.File(file).getAbsolutePath();
    }

    // Estado de la orden
    private static String obtenerEstadoOrden(Connection cn, int idOrden) {
        try (PreparedStatement ps = cn.prepareStatement("SELECT estado FROM orden WHERE id=?")) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (Exception ignored) {}
        return "ABIERTA";
    }

    // Descripción de repuesto o servicio
    private static String obtenerDescripcionItem(Connection cn, String tipo, int idItem) throws Exception {
        String tabla = "SERVICIO".equalsIgnoreCase(tipo) ? "servicio" : "repuesto";
        try (PreparedStatement ps = cn.prepareStatement("SELECT nombre FROM " + tabla + " WHERE id=?")) {
            ps.setInt(1, idItem);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "(sin nombre)";
            }
        }
    }

    private static String nv(String s) { return s == null ? "" : s; }

    private static String money(double v) { return String.format("%.2f", v); }
}
