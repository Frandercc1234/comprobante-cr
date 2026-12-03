# Skills del agente

Skills instaladas en `.claude/skills/` con `npx -y skills add <fuente> --skill <nombre> --agent claude-code` (paso A2 del blueprint). Las versiones exactas están en `skills-lock.json`.

Total: 11 skills (find-skills y 10 elegidas con ella). Aprobadas por el autor el 2026-12-02.

| Skill | Fuente | Commit | Por qué | Pasos |
|---|---|---|---|---|
| `find-skills` | vercel-labs/skills | `5c1615e` | Buscar e instalar skills para cada área del proyecto. | A, y cuando un paso necesite algo que ninguna skill cubra |
| `java-junit` | github/awesome-copilot | `248b8a4` | Pruebas JUnit 5 y AssertJ, JaCoCo y reglas para no saltarse ni desactivar pruebas que fallan. | 2–11, 16 |
| `java-springboot` | github/awesome-copilot | `248b8a4` | Controladores, errores `ProblemDetail` y configuración en Spring Boot 4. | 12 |
| `spring-boot-testing` | github/awesome-copilot | `248b8a4` | Pruebas de controladores con MockMvc. | 12 |
| `next-best-practices` | vercel-labs/openreview | `672deb2` | Convenciones del App Router: `generateStaticParams`, `not-found`, `next/font`, cabeceras. | 13–14 |
| `impeccable` | pbakaus/impeccable | `773cfb9` | Dirección de arte, crítica, auditoría y pulido de la interfaz. Pone el brief y `DESIGN.md` por encima de su propio criterio. | 13, 15 |
| `emil-design-eng` | emilkowalski/skills | `f2a50de` | Microinteracciones y animación. `DESIGN.md` §8 la nombra. | 13, 15 |
| `accessibility` | addyosmani/web-quality-skills | `afa8da9` | WCAG 2.2: teclado, foco, contraste, regiones `aria-live`. | 13, 15 |
| `playwright-best-practices` | currents-dev/playwright-best-practices-skill | `0b75b58` | Pruebas de extremo a extremo, axe y capturas responsive. | 13–15, 17 |
| `github-actions-hardening` | github/awesome-copilot | `248b8a4` | Permisos mínimos y acciones fijadas por SHA en `ci.yml` y `release.yml`. | 1, 17, 19 |
| `security-review` | getsentry/skills | `a582c51` | Revisión de seguridad OWASP: XXE, CORS, logs, Docker. | 2, 10, 12, 17 |

## Licencias

- Diez de las once skills se redistribuyen en `.claude/skills/` bajo la licencia de su repositorio de origen (MIT o Apache-2.0). Los textos están en `.claude/skills/THIRD-PARTY-LICENSES.md`; `security-review` trae su propio `LICENSE`.
- **`next-best-practices` no está en el repositorio.** Su origen (`vercel-labs/openreview`, que a su vez la tomó de `vercel-labs/next-skills`) no tiene archivo de licencia; solo el README de openreview dice "MIT". Sin una licencia clara no se redistribuye: está en `.gitignore` y queda registrada en `skills-lock.json` y en esta tabla. Para instalarla en otra máquina:

  ```
  npx -y skills add vercel-labs/openreview --skill next-best-practices --agent claude-code
  ```

## Notas

- **`DESIGN.md` manda** sobre cualquier sugerencia de `impeccable` o `emil-design-eng` (por ejemplo, la escala al presionar botones o el blur en transiciones solo se aplican si no contradicen `DESIGN.md`).
- **`impeccable`** descarga un binario en el primer uso y verifica su SHA-256 contra `engine-checksums.txt`, incluido en la skill. Análisis de skills.sh al instalar: Socket, una anomalía de severidad baja en `scripts/modern-screenshot.umd.js` (sin indicios de malware); Snyk, riesgo medio por dos avisos de nivel 0,10 (lectura de páginas web de terceros y comandos que cambian su propia configuración, como `hooks` y `pin`). No usar `/impeccable hooks`, `pin` ni `foundations` sin aprobación del autor.
- **`find-skills`** y **`emil-design-eng`**: Snyk, riesgo medio con un aviso cada una; Socket y Gen sin alertas.

## Descartadas

- **`design-taste-frontend`** (leonxlnx/taste-skill): la versión 2.5.1 arma sitios de empresa con hero, fotos, paletas al azar y elevación al pasar el cursor, lo que contradice `DESIGN.md` §3 y §6. Además instala un hook `Stop` que corre `node gate.mjs`.
- **`vercel-react-best-practices`** (vercel-labs/agent-skills): se superpone con `next-best-practices` y se enfoca en rendimiento, poco relevante para cuatro páginas.

## Áreas sin skill

No hay skills confiables (fuente reconocida y uso amplio) para XML/XSD/XAdES, diseño de librerías Java ni publicación en Maven Central. Esas partes se trabajan con la documentación oficial: JAXP, Apache Santuario, ETSI XAdES y Central Portal.
