package io.github.frandercc1234.comprobantecr.cli;

import io.github.frandercc1234.comprobantecr.Firmador;
import io.github.frandercc1234.comprobantecr.firma.VerificacionFirma;
import io.github.frandercc1234.comprobantecr.resultado.Hallazgo;
import java.io.PrintStream;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "verificar", description = "Verifica la firma de un comprobante.",
        footer = "%nSalida: 0 la firma verifica, 1 no verifica o no hay firma, 2 error de uso o de lectura.")
final class Verificar extends Comando {

    @Parameters(index = "0", paramLabel = "<firmado.xml>", description = "Comprobante firmado.")
    String archivo;

    Verificar(Entorno entorno) {
        super(entorno);
    }

    @Override
    public Integer call() {
        VerificacionFirma v = Firmador.verificar(Archivos.leer(archivo));
        PrintStream out = entorno.out();
        boolean color = entorno.color();
        out.println(Texto.limpiar(archivo) + ": " + (v.valida()
                ? Texto.color(color, Texto.VERDE, "LA FIRMA VERIFICA")
                : Texto.color(color, Texto.ROJO, "LA FIRMA NO VERIFICA"))
                + " (firmas: " + v.firmas() + ")");
        if (v.certificado() != null) {
            out.println("  Certificado incluido: "
                    + Texto.limpiar(v.certificado().getSubjectX500Principal().getName()));
        }
        out.println("  No se valida la cadena del certificado contra la CA del BCCR, ni su vigencia ni su "
                + "revocación: esto no identifica a quien firmó.");
        for (Hallazgo h : v.hallazgos()) {
            out.println();
            Texto.hallazgo(out, color, h);
        }
        return v.valida() ? VALIDO : CON_ERRORES;
    }
}
