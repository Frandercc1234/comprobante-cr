package io.github.frandercc1234.comprobantecr.reglas;

import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaBaseImponible;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaDescuento;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaExoneracion;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaImpuesto;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaImpuestoNeto;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaMontoTotal;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaSubtotal;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaTarifaCodigo;
import io.github.frandercc1234.comprobantecr.reglas.calculos.LineaTotal;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenComprobante;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenDescuentos;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenDesgloseImpuesto;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenExoneracion;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenImpuesto;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenImpuestoAsumido;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenOtrosCargos;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenTotalesVenta;
import io.github.frandercc1234.comprobantecr.reglas.calculos.ResumenVentaNeta;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClaveConsecutivo;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClaveDigitos;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClaveEmisor;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClaveFecha;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClavePais;
import io.github.frandercc1234.comprobantecr.reglas.clave.ClaveSituacion;
import io.github.frandercc1234.comprobantecr.reglas.clave.ConsecutivoFormato;
import io.github.frandercc1234.comprobantecr.reglas.clave.ConsecutivoTipo;
import io.github.frandercc1234.comprobantecr.reglas.documento.CabysFormato;
import io.github.frandercc1234.comprobantecr.reglas.documento.CondicionVenta;
import io.github.frandercc1234.comprobantecr.reglas.documento.CondicionVentaTrece;
import io.github.frandercc1234.comprobantecr.reglas.documento.FechaFormato;
import io.github.frandercc1234.comprobantecr.reglas.documento.FechaFutura;
import io.github.frandercc1234.comprobantecr.reglas.documento.MedioPago;
import io.github.frandercc1234.comprobantecr.reglas.documento.MonedaTipoCambio;
import io.github.frandercc1234.comprobantecr.reglas.documento.OtrosCargos;
import io.github.frandercc1234.comprobantecr.reglas.documento.ReferenciaDatos;
import io.github.frandercc1234.comprobantecr.reglas.documento.ValorPositivo;
import io.github.frandercc1234.comprobantecr.reglas.firma.FirmaIntegridad;
import io.github.frandercc1234.comprobantecr.reglas.firma.FirmaPresente;
import io.github.frandercc1234.comprobantecr.reglas.firma.FirmaXades;
import io.github.frandercc1234.comprobantecr.reglas.partes.CorreoFormato;
import io.github.frandercc1234.comprobantecr.reglas.partes.IdentificacionFormato;
import io.github.frandercc1234.comprobantecr.reglas.partes.TelefonoFormato;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Registro de los conjuntos de reglas. Las reglas se listan a mano, sin reflexión ni escaneo del classpath:
 * agregar una regla es agregar su clase a la lista de su conjunto.
 *
 * <p>El conjunto {@code 4.4-2026-04} tiene las 42 reglas: clave y consecutivo, partes, documento, cálculo y firma.
 */
public final class CatalogoReglas {

    public static final String ID_VIGENTE = "4.4-2026-04";

    private static final List<Regla> REGLAS_4_4_2026_04 = List.of(
            // Clave y consecutivo.
            new ClaveDigitos(),
            new ClavePais(),
            new ClaveFecha(),
            new ClaveEmisor(),
            new ClaveConsecutivo(),
            new ClaveSituacion(),
            new ConsecutivoTipo(),
            new ConsecutivoFormato(),
            // Partes.
            new IdentificacionFormato(),
            new CorreoFormato(),
            new TelefonoFormato(),
            // Documento.
            new FechaFormato(),
            new FechaFutura(),
            new CondicionVenta(),
            new CondicionVentaTrece(),
            new MonedaTipoCambio(),
            new CabysFormato(),
            new MedioPago(),
            new OtrosCargos(),
            new ReferenciaDatos(),
            new ValorPositivo(),
            // Cálculos.
            new LineaMontoTotal(),
            new LineaDescuento(),
            new LineaSubtotal(),
            new LineaBaseImponible(),
            new LineaTarifaCodigo(),
            new LineaImpuesto(),
            new LineaExoneracion(),
            new LineaImpuestoNeto(),
            new LineaTotal(),
            new ResumenTotalesVenta(),
            new ResumenExoneracion(),
            new ResumenDescuentos(),
            new ResumenVentaNeta(),
            new ResumenImpuesto(),
            new ResumenDesgloseImpuesto(),
            new ResumenImpuestoAsumido(),
            new ResumenOtrosCargos(),
            new ResumenComprobante(),
            // Firma.
            new FirmaPresente(),
            new FirmaIntegridad(),
            new FirmaXades());

    private static final List<ConjuntoReglas> CONJUNTOS = List.of(
            new ConjuntoReglas(ID_VIGENTE, YearMonth.of(2026, 4), true, REGLAS_4_4_2026_04));

    private CatalogoReglas() {}

    public static List<ConjuntoReglas> conjuntos() {
        return CONJUNTOS;
    }

    public static ConjuntoReglas vigente() {
        return CONJUNTOS.stream().filter(ConjuntoReglas::vigente).findFirst().orElseThrow();
    }

    public static Optional<ConjuntoReglas> porId(String id) {
        return CONJUNTOS.stream().filter(c -> c.id().equals(id)).findFirst();
    }
}
