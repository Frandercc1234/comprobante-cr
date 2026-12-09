package io.github.frandercc1234.comprobantecr.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

class ResolutorIpTest {

    private static MockHttpServletRequest solicitud(String remota, String... xff) {
        MockHttpServletRequest s = new MockHttpServletRequest();
        s.setRemoteAddr(remota);
        for (String v : xff) {
            s.addHeader("X-Forwarded-For", v);
        }
        return s;
    }

    @Test
    void conUnProxyConfiableUsaElUltimoValor() {
        ResolutorIp r = new ResolutorIp(1);

        assertThat(r.clave(solicitud("10.0.0.5", "203.0.113.1"))).isEqualTo("203.0.113.1");
        assertThat(r.clave(solicitud("10.0.0.5", "6.6.6.6, 7.7.7.7, 203.0.113.1"))).isEqualTo("203.0.113.1");
    }

    @Test
    void variasCabecerasSeLeenComoUnaListaEnOrden() {
        assertThat(new ResolutorIp(1).clave(solicitud("10.0.0.5", "6.6.6.6", "203.0.113.2"))).isEqualTo("203.0.113.2");
        assertThat(new ResolutorIp(2).clave(solicitud("10.0.0.5", "6.6.6.6, 198.51.100.3", "203.0.113.2")))
                .isEqualTo("198.51.100.3");
    }

    @Test
    void conCeroProxiesIgnoraLaCabecera() {
        assertThat(new ResolutorIp(0).clave(solicitud("192.0.2.9", "203.0.113.1"))).isEqualTo("192.0.2.9");
    }

    @Test
    void sinCabeceraOConMenosValoresUsaLaConexion() {
        assertThat(new ResolutorIp(1).clave(solicitud("192.0.2.9"))).isEqualTo("192.0.2.9");
        assertThat(new ResolutorIp(2).clave(solicitud("192.0.2.9", "203.0.113.1"))).isEqualTo("192.0.2.9");
    }

    @ParameterizedTest
    @ValueSource(strings = {"basura", "unknown", "999.1.1.1", "localhost", "evil.example.com", "1.2.3", "::g",
            "fe80::1%eth0", ""})
    void unValorQueNoEsIpUsaLaConexion(String valor) {
        assertThat(new ResolutorIp(1).clave(solicitud("192.0.2.9", "1.1.1.1, " + valor))).isEqualTo("192.0.2.9");
    }

    @Test
    void ipv6SeAgrupaPorSlash64YAdmiteCorchetes() {
        ResolutorIp r = new ResolutorIp(1);
        String a = r.clave(solicitud("10.0.0.5", "2001:db8:aa:bb::1"));

        assertThat(r.clave(solicitud("10.0.0.5", "[2001:db8:aa:bb:ffff:1:2:3]"))).isEqualTo(a);
        assertThat(r.clave(solicitud("10.0.0.5", "2001:db8:aa:bc::1"))).isNotEqualTo(a);
        assertThat(r.clave(solicitud("10.0.0.5", "::ffff:203.0.113.7"))).isEqualTo("203.0.113.7");
    }
}
