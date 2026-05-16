INSERT INTO polizas (id, tipo, estado, tomador_id, asegurado_id, beneficiario_id, fecha_inicio, fecha_fin, canon_mensual, prima_total)
VALUES ('a1111111-1111-1111-1111-111111111111', 'INDIVIDUAL', 'ACTIVA', 'TOM-001', 'ASE-001', 'BEN-001', '2024-01-01', '2024-12-31', 1500000.00, 18000000.00);

INSERT INTO polizas (id, tipo, estado, tomador_id, asegurado_id, beneficiario_id, fecha_inicio, fecha_fin, canon_mensual, prima_total)
VALUES ('b2222222-2222-2222-2222-222222222222', 'COLECTIVA', 'ACTIVA', 'INM-001', 'ASE-COL', 'BEN-COL', '2024-06-01', '2025-05-31', 2500000.00, 30000000.00);

INSERT INTO polizas (id, tipo, estado, tomador_id, asegurado_id, beneficiario_id, fecha_inicio, fecha_fin, canon_mensual, prima_total)
VALUES ('c3333333-3333-3333-3333-333333333333', 'COLECTIVA', 'CANCELADA', 'INM-002', 'ASE-COL2', 'BEN-COL2', '2023-01-01', '2023-12-31', 2000000.00, 24000000.00);

INSERT INTO riesgos (id, poliza_id, estado, descripcion, fecha_inclusion, fecha_cancelacion)
VALUES ('r1111111-1111-1111-1111-111111111111', 'a1111111-1111-1111-1111-111111111111', 'ACTIVO', 'Apartamento 301', '2024-01-01', NULL);

INSERT INTO riesgos (id, poliza_id, estado, descripcion, fecha_inclusion, fecha_cancelacion)
VALUES ('r2222222-2222-2222-2222-222222222222', 'b2222222-2222-2222-2222-222222222222', 'ACTIVO', 'Local comercial 12', '2024-06-01', NULL);

INSERT INTO riesgos (id, poliza_id, estado, descripcion, fecha_inclusion, fecha_cancelacion)
VALUES ('r3333333-3333-3333-3333-333333333333', 'b2222222-2222-2222-2222-222222222222', 'ACTIVO', 'Oficina 502', '2024-07-15', NULL);

INSERT INTO riesgos (id, poliza_id, estado, descripcion, fecha_inclusion, fecha_cancelacion)
VALUES ('r4444444-4444-4444-4444-444444444444', 'c3333333-3333-3333-3333-333333333333', 'CANCELADO', 'Bodega 8', '2023-01-01', '2023-06-01');
