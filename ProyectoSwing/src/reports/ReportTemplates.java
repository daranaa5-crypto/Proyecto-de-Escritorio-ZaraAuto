/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : CENTRALIZA LOS FORMATOS DE ENCABEZADO, PIE DE PAGINA, ESTILOS Y TEXTO , QUE SE UTILIZAN EN EL REPORTE FINAL


*/
package reports;

public class ReportTemplates {

    public static String ordenJRXML(){
        return """
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE jasperReport PUBLIC "-//JasperReports//DTD Report Design//EN" "http://jasperreports.sourceforge.net/dtds/jasperreport.dtd">
<jasperReport name="ordenDetalle" pageWidth="595" pageHeight="842" columnWidth="555" leftMargin="20" rightMargin="20" topMargin="20" bottomMargin="20">
    <parameter name="LOGO" class="java.io.InputStream"/>
    <parameter name="EMPRESA" class="java.lang.String"/>
    <parameter name="NIT" class="java.lang.String"/>
    <parameter name="DIRECCION" class="java.lang.String"/>
    <parameter name="TELEFONO" class="java.lang.String"/>
    <parameter name="WEB" class="java.lang.String"/>
    <parameter name="ORDEN_ID" class="java.lang.Integer"/>

    <queryString>
        <![CDATA[
        SELECT o.id AS orden_id, o.fecha, o.observaciones, o.estado,
               c.nombre AS cliente, c.nit, c.telefono, c.email, c.direccion,
               v.placa, v.marca, v.modelo, v.anio,
               d.id AS det_id, d.tipo,
               CASE WHEN d.tipo='SERVICIO' THEN s.nombre ELSE r.nombre END AS item_nombre,
               d.cantidad, d.precio, (d.cantidad*d.precio) AS importe
        FROM orden o
        JOIN vehiculo v ON o.id_vehiculo=v.id
        JOIN cliente c ON v.id_cliente=c.id
        LEFT JOIN orden_detalle d ON d.id_orden=o.id
        LEFT JOIN servicio s ON (d.tipo='SERVICIO' AND s.id=d.id_item)
        LEFT JOIN repuesto r ON (d.tipo='REPUESTO' AND r.id=d.id_item)
        WHERE o.id=$P{ORDEN_ID}
        ORDER BY d.id
        ]]>
    </queryString>

    <field name="orden_id" class="java.lang.Integer"/>
    <field name="fecha" class="java.sql.Timestamp"/>
    <field name="observaciones" class="java.lang.String"/>
    <field name="estado" class="java.lang.String"/>
    <field name="cliente" class="java.lang.String"/>
    <field name="nit" class="java.lang.String"/>
    <field name="telefono" class="java.lang.String"/>
    <field name="email" class="java.lang.String"/>
    <field name="direccion" class="java.lang.String"/>
    <field name="placa" class="java.lang.String"/>
    <field name="marca" class="java.lang.String"/>
    <field name="modelo" class="java.lang.String"/>
    <field name="anio" class="java.lang.Integer"/>
    <field name="det_id" class="java.lang.Integer"/>
    <field name="tipo" class="java.lang.String"/>
    <field name="item_nombre" class="java.lang.String"/>
    <field name="cantidad" class="java.lang.Integer"/>
    <field name="precio" class="java.lang.Double"/>
    <field name="importe" class="java.lang.Double"/>

    <variable name="SUBTOTAL" class="java.lang.Double" calculation="Sum"><variableExpression><![CDATA[$F{importe}]]></variableExpression></variable>
    <variable name="IVA" class="java.lang.Double" calculation="Nothing"><initialValueExpression><![CDATA[$V{SUBTOTAL}*0.12]]></initialValueExpression></variable>
    <variable name="TOTAL" class="java.lang.Double" calculation="Nothing"><initialValueExpression><![CDATA[$V{SUBTOTAL}+$V{IVA}]]></initialValueExpression></variable>

    <title>
      <band height="110">
        <image><reportElement x="0" y="0" width="100" height="80"/><imageExpression><![CDATA[$P{LOGO}]]></imageExpression></image>
        <staticText><reportElement x="110" y="0" width="445" height="24"/><text><![CDATA[$P{EMPRESA}]]></text></staticText>
        <textField><reportElement x="110" y="26" width="445" height="16"/><textFieldExpression><![CDATA["NIT: "+$P{NIT}]]></textFieldExpression></textField>
        <textField><reportElement x="110" y="44" width="445" height="16"/><textFieldExpression><![CDATA[$P{DIRECCION}]]></textFieldExpression></textField>
        <textField><reportElement x="110" y="62" width="445" height="16"/><textFieldExpression><![CDATA["Tel: "+$P{TELEFONO}+" | "+$P{WEB}]]></textFieldExpression></textField>
        <line><reportElement x="0" y="88" width="555" height="1"/></line>
        <textField><reportElement x="0" y="92" width="270" height="16"/><textFieldExpression><![CDATA["ORDEN No. "+$F{orden_id}+" ("+$F{estado}+")"]]></textFieldExpression></textField>
        <textField><reportElement x="285" y="92" width="270" height="16"/><textFieldExpression><![CDATA[$F{fecha}.toString()]]></textFieldExpression></textField>
      </band>
    </title>

    <pageHeader>
      <band height="45">
        <textField><reportElement x="0" y="0" width="270" height="16"/><textFieldExpression><![CDATA["Cliente: "+$F{cliente}+"   NIT: "+$F{nit}]]></textFieldExpression></textField>
        <textField><reportElement x="285" y="0" width="270" height="16"/><textFieldExpression><![CDATA["Tel: "+$F{telefono}]]></textFieldExpression></textField>
        <textField><reportElement x="0" y="18" width="555" height="16"/><textFieldExpression><![CDATA["Dirección: "+$F{direccion}]]></textFieldExpression></textField>
        <textField><reportElement x="0" y="34" width="555" height="16"/><textFieldExpression><![CDATA["Vehículo: "+$F{placa}+"  "+$F{marca}+" "+$F{modelo}+"  Año: "+$F{anio}]]></textFieldExpression></textField>
      </band>
    </pageHeader>

    <columnHeader>
      <band height="18">
        <staticText><reportElement x="0"   y="0" width="80" height="18"/><text>TIPO</text></staticText>
        <staticText><reportElement x="80"  y="0" width="290" height="18"/><text>DESCRIPCIÓN</text></staticText>
        <staticText><reportElement x="370" y="0" width="60" height="18"/><text>CANT/HR</text></staticText>
        <staticText><reportElement x="430" y="0" width="60" height="18"/><text>PRECIO</text></staticText>
        <staticText><reportElement x="490" y="0" width="65" height="18"/><text>IMPORTE</text></staticText>
      </band>
    </columnHeader>

    <detail>
      <band height="18">
        <textField><reportElement x="0"   y="0" width="80" height="18"/><textFieldExpression><![CDATA[$F{tipo}]]></textFieldExpression></textField>
        <textField><reportElement x="80"  y="0" width="290" height="18"/><textFieldExpression><![CDATA[$F{item_nombre}]]></textFieldExpression></textField>
        <textField><reportElement x="370" y="0" width="60" height="18"/><textFieldExpression><![CDATA[$F{cantidad}]]></textFieldExpression></textField>
        <textField><reportElement x="430" y="0" width="60" height="18"/><textFieldExpression><![CDATA[$F{precio}]]></textFieldExpression></textField>
        <textField><reportElement x="490" y="0" width="65" height="18"/><textFieldExpression><![CDATA[$F{importe}]]></textFieldExpression></textField>
      </band>
    </detail>

    <summary>
      <band height="85">
        <line><reportElement x="370" y="0" width="185" height="1"/></line>
        <textField><reportElement x="370" y="6" width="85" height="18"/><textFieldExpression><![CDATA["SUBTOTAL:"]]></textFieldExpression></textField>
        <textField><reportElement x="455" y="6" width="100" height="18"/><textFieldExpression><![CDATA[$V{SUBTOTAL}]]></textFieldExpression></textField>
        <textField><reportElement x="370" y="26" width="85" height="18"/><textFieldExpression><![CDATA["IVA (12%):"]]></textFieldExpression></textField>
        <textField><reportElement x="455" y="26" width="100" height="18"/><textFieldExpression><![CDATA[$V{IVA}]]></textFieldExpression></textField>
        <textField><reportElement x="370" y="46" width="85" height="18"/><textFieldExpression><![CDATA["TOTAL:"]]></textFieldExpression></textField>
        <textField><reportElement x="455" y="46" width="100" height="18"/><textFieldExpression><![CDATA[$V{TOTAL}]]></textFieldExpression></textField>
        <textField><reportElement x="0" y="64" width="555" height="18"/><textFieldExpression><![CDATA["Obs.: " + ($F{observaciones}==null? "" : $F{observaciones})]]></textFieldExpression></textField>
      </band>
    </summary>
</jasperReport>
""";
    }
}
