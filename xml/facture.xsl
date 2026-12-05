<?xml version="1.0" encoding="UTF-8"?>
<!-- FactuPro : transformation XSLT 1.0 d'un lot de factures en page HTML -->
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:f="http://factupro.sfax.tn/facture">
  <xsl:output method="html" encoding="UTF-8" indent="yes"/>

  <xsl:template match="/">
    <html>
      <head>
        <meta charset="UTF-8"/>
        <title>FactuPro - Récapitulatif des factures</title>
        <style>
          body{font-family:Arial,sans-serif;margin:2rem}
          table{border-collapse:collapse;width:100%}
          th,td{border:1px solid #ccc;padding:6px 10px;text-align:left}
          th{background:#1f4e79;color:#fff}
          td.num{text-align:right}
          .PAYEE{color:#2e7d32} .EMISE{color:#e65100} .ANNULEE{color:#9e9e9e} .BROUILLON{color:#1565c0}
        </style>
      </head>
      <body>
        <h2>Récapitulatif des factures (<xsl:value-of select="count(//f:facture)"/>)</h2>
        <table>
          <tr><th>Numéro</th><th>Client</th><th>Émission</th><th>Échéance</th><th>Statut</th><th>Total TTC (TND)</th></tr>
          <xsl:for-each select="f:factures/f:facture">
            <xsl:sort select="@numero"/>
            <tr>
              <td><xsl:value-of select="@numero"/></td>
              <td><xsl:value-of select="f:client/f:nom"/></td>
              <td><xsl:value-of select="f:dateEmission"/></td>
              <td><xsl:value-of select="f:dateEcheance"/></td>
              <td class="{@statut}"><xsl:value-of select="@statut"/></td>
              <td class="num"><xsl:value-of select="format-number(f:totalTTC, '#,##0.000')"/></td>
            </tr>
          </xsl:for-each>
          <tr>
            <th colspan="5">Total encaissé (factures PAYEE)</th>
            <th class="num"><xsl:value-of select="format-number(sum(//f:facture[@statut='PAYEE']/f:totalTTC), '#,##0.000')"/></th>
          </tr>
        </table>
      </body>
    </html>
  </xsl:template>
</xsl:stylesheet>
