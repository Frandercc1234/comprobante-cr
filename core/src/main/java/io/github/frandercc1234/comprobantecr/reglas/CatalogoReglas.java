package io.github.frandercc1234.comprobantecr.reglas;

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
 * <p>Ya están las de clave y consecutivo, partes y documento; los pasos 8 y 10 agregan las de cálculo
 * y firma.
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
            // Documento. Los pasos 8 y 10 agregan las demás.
            new FechaFormato(),
            new FechaFutura(),
            new CondicionVenta(),
            new CondicionVentaTrece(),
            new MonedaTipoCambio(),
            new CabysFormato(),
            new MedioPago(),
            new OtrosCargos(),
            new ReferenciaDatos(),
            new ValorPositivo());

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
