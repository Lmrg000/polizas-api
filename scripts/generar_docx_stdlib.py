# -*- coding: utf-8 -*-
"""Genera .docx usando solo biblioteca estándar (zip + XML)."""

import zipfile
from pathlib import Path
from xml.sax.saxutils import escape

OUTPUT_DOWNLOADS = Path(r"C:\Users\Lmigu\Downloads\LuisMiguel_Russy_Prueba_Tecnica.docx")
OUTPUT = Path(__file__).resolve().parent.parent / "LuisMiguel_Russy_Prueba_Tecnica.docx"
SVG = Path(r"C:\Users\Lmigu\polizas-api\docs\diagrama-arquitectura.svg")

SECTIONS = [
    ("PRUEBA TÉCNICA — Desarrollador TI / Sénior", True),
    ("Luis Miguel Russy González | luisrussy20@gmail.com | Bogotá 2025", False),
    ("", False),
    ("MÓDULO 1 — Diseño de Sistema", True),
    ("Arquitectura de microservicios con API Gateway, database-per-service, broker Kafka/RabbitMQ.", False),
    ("Patrones: Hexagonal (ACL al CORE), Event-Driven (notificaciones/CORE), CQRS (lecturas intensivas).", False),
    ("Modelo: Poliza, Riesgo, Renovacion, Notificacion, Evento CORE.", False),
    ("Escalabilidad: K8s HPA, réplicas lectura, particiones Kafka.", False),
    ("Observabilidad: ELK, Jaeger, Prometheus/Grafana.", False),
    ("Tolerancia: Circuit Breaker, retries, DLQ.", False),
    ("Versionamiento: /api/v1, OpenAPI, deprecación 6 meses.", False),
    ("", False),
    ("[Ver diagrama en: polizas-api/docs/diagrama-arquitectura.svg — abrir en navegador o insertar imagen en Word]", False),
    ("", False),
    ("MÓDULO 2 — API Spring Boot (polizas-api)", True),
    ("Repo: https://github.com/Lmrg000/polizas-api", False),
    ("GET /api/v1/polizas | GET /polizas/{id}/riesgos | POST renovar | cancelar | riesgos | POST /riesgos/{id}/cancelar", False),
    ("Mock: POST /core-mock/evento | Seguridad: x-api-key: 123456", False),
    ("", False),
    ("MÓDULO 3 — SQL", True),
    ("1) Índices country + covering index orders. 2) Particionamiento. 3) Vista materializada + Redis.", False),
    ("", False),
    ("MÓDULO 4 — Git", True),
    ("git cherry-pick <hash> en feature/new-login para traer solo el fix de seguridad.", False),
    ("", False),
    ("MÓDULO 5 — Liderazgo", True),
    ("Prioridades: estabilizar, deuda, code review, MVP, mentoring.", False),
    ("Métricas: MTTR, lead time, cobertura, defect escape.", False),
]


def paragraph_xml(text, heading=False):
    text = escape(text)
    if heading:
        return (
            f'<w:p><w:pPr><w:pStyle w:val="Heading1"/></w:pPr>'
            f'<w:r><w:rPr><w:b/><w:sz w:val="28"/></w:rPr><w:t>{text}</w:t></w:r></w:p>'
        )
    return f'<w:p><w:r><w:t xml:space="preserve">{text}</w:t></w:r></w:p>'


def build_document_xml():
    body = "".join(paragraph_xml(t, h) for t, h in SECTIONS)
    return (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        f"<w:body>{body}<w:sectPr/></w:body></w:document>"
    )


def write_docx():
    content_types = """<?xml version="1.0" encoding="UTF-8"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""
    rels = """<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""
    doc_rels = """<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"></Relationships>"""

    for target in (OUTPUT, OUTPUT_DOWNLOADS):
        target.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as z:
            z.writestr("[Content_Types].xml", content_types)
            z.writestr("_rels/.rels", rels)
            z.writestr("word/_rels/document.xml.rels", doc_rels)
            z.writestr("word/document.xml", build_document_xml())
        print("Generado:", target)


if __name__ == "__main__":
    write_docx()
