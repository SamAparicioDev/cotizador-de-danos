-- V5: Secuencia para generación de folios de cotización únicos y atómicos.
-- Usada por FolioGeneratorJpaAdapter en plataforma-core-ohs (SPEC-002).
-- El folio resultante tiene formato: COT-XXXXXX (6 dígitos con padding de ceros).
CREATE SEQUENCE IF NOT EXISTS folio_sequence START 1 INCREMENT 1;
