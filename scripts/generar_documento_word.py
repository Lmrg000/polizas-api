# -*- coding: utf-8 -*-
"""Genera documento Word editable con respuestas completas y diagrama."""

from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Inches, Pt, RGBColor

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_DIR = SCRIPT_DIR.parent
OUTPUT = Path(r"C:\Users\Lmigu\Downloads\LuisMiguel_Russy_Prueba_Tecnica.docx")
DIAGRAM_SVG = PROJECT_DIR / "docs" / "diagrama-arquitectura.svg"
DIAGRAM_PNG = PROJECT_DIR / "diagrama-arquitectura.png"


def convert_diagram():
    if DIAGRAM_PNG.exists():
        return DIAGRAM_PNG
    try:
        import cairosvg
        cairosvg.svg2png(url=str(DIAGRAM_SVG), write_to=str(DIAGRAM_PNG), output_width=1600)
        return DIAGRAM_PNG
    except Exception as e:
        print("Aviso: no se pudo convertir SVG a PNG:", e)
        return None


def h(doc, text, level=1):
    doc.add_heading(text, level=level)


def p(doc, text, bold=False):
    para = doc.add_paragraph()
    run = para.add_run(text)
    run.bold = bold
    run.font.size = Pt(11)
    return para


def bullet(doc, text):
    para = doc.add_paragraph(text, style="List Bullet")
    para.runs[0].font.size = Pt(11)


def main():
    doc = Document()
    normal = doc.styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(11)

    t = doc.add_heading("PRUEBA TÉCNICA", 0)
    t.alignment = WD_ALIGN_PARAGRAPH.CENTER
    sub = doc.add_paragraph("Desarrollador TI / Sénior")
    sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for line in [
        "Luis Miguel Russy González",
        "Full Stack Developer | Backend Developer | Software Engineer",
        "luisrussy20@gmail.com | (+57) 318 444 4402",
        "linkedin.com/in/lmrg1",
        "Bogotá, Colombia — 2025",
    ]:
        x = doc.add_paragraph(line)
        x.alignment = WD_ALIGN_PARAGRAPH.CENTER

    doc.add_page_break()

    # === MÓDULO 1 ===
    h(doc, "MÓDULO 1 — Diseño de Sistema (System Design)", 1)
    h(doc, "1. Arquitectura de Alto Nivel", 2)
    p(doc,
      "La plataforma de Gestión de Pólizas se diseña bajo una arquitectura de microservicios, "
      "expuesta a través de un API Gateway central que enruta el tráfico hacia los servicios especializados. "
      "Cada servicio posee su propia base de datos (database-per-service), garantizando bajo acoplamiento y alta cohesión. "
      "La comunicación entre servicios críticos de escritura se realiza de forma asíncrona mediante un Message Broker "
      "(Kafka / RabbitMQ), mientras que las consultas de lectura se resuelven de forma sincrónica vía REST o gRPC.")

    h(doc, "2. Tres Patrones de Arquitectura Seleccionados", 2)
    p(doc, "Patrón 1 — Arquitectura Hexagonal (Ports & Adapters)", bold=True)
    p(doc,
      "Justificación: Cada microservicio (Pólizas, Riesgos, Notificaciones, Adapter CORE) encapsula su lógica de negocio "
      "en el núcleo (domain) y expone puertos de entrada (REST controllers) y salida (repositorios, clientes externos). "
      "Esto permite integrar el CORE legado en WebLogic como un adaptador de salida sin contaminar el dominio.")

    p(doc, "Patrón 2 — Event-Driven Architecture (EDA)", bold=True)
    p(doc,
      "Justificación: Las acciones que modifican estado publican eventos al broker. El Servicio de Notificaciones y el "
      "Adapter CORE son consumidores. Esto desacopla productores de consumidores y habilita resiliencia con reintentos.")

    p(doc, "Patrón 3 — CQRS", bold=True)
    p(doc,
      "Justificación: Separar modelos de lectura y escritura permite escalar independientemente cada lado y optimizar "
      "consultas read-side con vistas materializadas, manteniendo consistencia eventual mediante eventos.")

    h(doc, "3. Modelo de Datos Principal", 2)
    bullet(doc, "Poliza: id (UUID), tipo, estado, tomador_id, asegurado_id, beneficiario_id, fechas, canon_mensual, prima_total, ipc_aplicado")
    bullet(doc, "Riesgo: id, poliza_id, estado, descripcion, fecha_inclusion, fecha_cancelacion")
    bullet(doc, "Renovacion, Notificacion, Evento CORE para trazabilidad e integración")

    h(doc, "4. Estrategias Transversales", 2)
    p(doc, "Escalabilidad", bold=True)
    bullet(doc, "Microservicios en Docker/Kubernetes con HPA")
    bullet(doc, "API Gateway con rate limiting y balanceo")
    bullet(doc, "Réplicas de lectura y particionamiento Kafka")

    p(doc, "Logs y Observabilidad", bold=True)
    bullet(doc, "ELK para logs estructurados JSON")
    bullet(doc, "OpenTelemetry + Jaeger para trazabilidad")
    bullet(doc, "Prometheus + Grafana y alertas PagerDuty/OpsGenie")

    p(doc, "Tolerancia a Fallos", bold=True)
    bullet(doc, "Circuit Breaker (Resilience4j) en CORE legado")
    bullet(doc, "Retries con backoff exponencial y DLQ")
    bullet(doc, "Health checks y reinicio automático en K8s")

    p(doc, "Versionamiento de APIs", bold=True)
    bullet(doc, "URI /api/v1/polizas, deprecación mínima 6 meses")
    bullet(doc, "OpenAPI 3.x (Swagger UI) por versión")

    h(doc, "5. Diagrama de Componentes (Vista de Alto Nivel)", 2)
    png = convert_diagram()
    if png:
        doc.add_picture(str(png), width=Inches(6.8))
        cap = doc.add_paragraph("Figura 1 — Arquitectura de microservicios (Gestión de Pólizas)")
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        cap.runs[0].italic = True
        cap.runs[0].font.size = Pt(10)
        cap.runs[0].font.color.rgb = RGBColor(80, 80, 80)
    else:
        p(doc, "Inserte la imagen desde: polizas-api/docs/diagrama-arquitectura.svg")

    p(doc,
      "Nota: El Adapter CORE actúa como Anti-Corruption Layer (ACL): traduce los comandos del dominio al contrato "
      "SOAP/REST del sistema legado en WebLogic.")

    doc.add_page_break()

    # === MÓDULO 2 ===
    h(doc, "MÓDULO 2 — Prueba Técnica Práctica (Hands-on Code Challenge)", 1)
    p(doc, "Repositorio GitHub: https://github.com/Lmrg000/polizas-api", bold=True)
    p(doc, "Implementación: Spring Boot 3.2, Java 17, H2 en memoria, capas controller/service/repository.")

    h(doc, "Endpoints implementados", 2)
    bullet(doc, "GET /api/v1/polizas?tipo=&estado= — Listar pólizas")
    bullet(doc, "GET /api/v1/polizas/{id}/riesgos — Riesgos de una póliza")
    bullet(doc, "POST /api/v1/polizas/{id}/renovar — IPC incrementa canon y prima, estado RENOVADA")
    bullet(doc, "POST /api/v1/polizas/{id}/cancelar — Cancela póliza y riesgos en cascada")
    bullet(doc, "POST /api/v1/polizas/{id}/riesgos — Solo COLECTIVA")
    bullet(doc, "POST /api/v1/riesgos/{id}/cancelar — Cancelar riesgo")
    bullet(doc, "POST /core-mock/evento — Mock integración CORE")

    h(doc, "Reglas de negocio", 2)
    bullet(doc, "Póliza individual: máximo 1 riesgo")
    bullet(doc, "No renovar póliza cancelada")
    bullet(doc, "Cancelación de póliza cancela todos los riesgos")
    bullet(doc, "Agregar riesgo valida tipo COLECTIVA")
    bullet(doc, "Header obligatorio: x-api-key: 123456")

    doc.add_page_break()

    # === MÓDULO 3 ===
    h(doc, "MÓDULO 3 — Conocimientos en Base de Datos (SQL / PL/SQL)", 1)
    p(doc, "Consulta problemática: JOIN orders (10M) + customers (500K) WHERE country = 'México'.")

    p(doc, "Estrategia 1 — Índices Selectivos", bold=True)
    p(doc, "CREATE INDEX idx_customers_country ON customers (country);")
    p(doc, "CREATE INDEX idx_orders_customer_covering ON orders (customer_id, order_id, order_date, total_amount);")
    p(doc, "Impacto esperado: reducción 60-80% en tiempo de consulta.")

    p(doc, "Estrategia 2 — Particionamiento", bold=True)
    p(doc, "PARTITION BY RANGE en orders (order_date) y PARTITION BY LIST en customers (country).")
    p(doc, "Impacto esperado: reducción 80-95% eliminando scans innecesarios.")

    p(doc, "Estrategia 3 — Vistas Materializadas y Caché", bold=True)
    p(doc, "CREATE MATERIALIZED VIEW mv_pedidos_mexico con refresh programado (DBMS_SCHEDULER).")
    p(doc, "Complemento con Redis/Memcached para consultas repetidas.")

    doc.add_page_break()

    # === MÓDULO 4 ===
    h(doc, "MÓDULO 4 — Conocimientos en Versionamiento (Git / GitHub)", 1)
    p(doc, "Estrategia: git cherry-pick <hash-del-fix-de-seguridad>")
    p(doc, "Pasos: git checkout feature/new-login → git cherry-pick a3f9c21 → resolver conflictos si aplica.")
    p(doc, "Razón: cherry-pick es quirúrgico; merge/rebase traerían todo main desde la divergencia.")

    # === MÓDULO 5 ===
    h(doc, "MÓDULO 5 — Evaluación de Liderazgo Técnico y Gestión", 1)
    h(doc, "Pregunta 1 — 5 prioridades (primeras 2 semanas)", 2)
    bullet(doc, "1. Estabilizar operación (incident review de 10 casos críticos)")
    bullet(doc, "2. Mapear y clasificar deuda técnica (crítica/moderada/baja)")
    bullet(doc, "3. Estándares mínimos de code review y branch protection")
    bullet(doc, "4. Plan de entrega realista (MVP negociado con datos)")
    bullet(doc, "5. Plan de capacitación juniors (pair programming)")

    h(doc, "Pregunta 2 — Organización del equipo", 2)
    bullet(doc, "Célula estabilidad, célula delivery, célula crecimiento")
    bullet(doc, "Sprints de 1 semana, daily de impedimentos, on-call rotativo")
    bullet(doc, "Retrospectiva quincenal")

    h(doc, "Pregunta 3 — Métricas", 2)
    bullet(doc, "MTTR, incidentes recurrentes, error rate 5xx")
    bullet(doc, "Lead time, cycle time, deployment frequency")
    bullet(doc, "Cobertura tests, defect escape rate, PR review time")

    h(doc, "Pregunta 4 — Prácticas obligatorias", 2)
    bullet(doc, "Code review, lint en CI, tests 70% en críticos")
    bullet(doc, "Conventional Commits, feature flags, pipeline CI/CD verde")

    h(doc, "Pregunta 5 — Presión del negocio", 2)
    bullet(doc, "Traducir riesgo a lenguaje de negocio con datos")
    bullet(doc, "Negociar alcance, no calidad")
    bullet(doc, "Visibilidad semanal y quick wins en semana 1")

    p(doc, "")
    p(doc, "Luis Miguel Russy González — luisrussy20@gmail.com — 2025")

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    doc.save(OUTPUT)
    print("OK:", OUTPUT)


if __name__ == "__main__":
    main()
