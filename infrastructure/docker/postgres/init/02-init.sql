-- ============================================================
-- pgvector configuration
-- ============================================================

CREATE EXTENSION IF NOT EXISTS vector;

-- ============================================================
-- Vector index
--
-- IMPORTANT:
-- This assumes document_chunks.embedding uses 1536 dimensions.
--
-- If your embedding model has another dimension, change:
--
--     vector(1536)
--
-- in 01-init.sql.
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_document_chunks_embedding
ON document_chunks
USING hnsw (embedding vector_cosine_ops);

-- ============================================================
-- Example similarity search
--
-- SELECT
--     id,
--     document_id,
--     page_number,
--     content,
--     1 - (embedding <=> '[0.1,0.2,...]'::vector) AS similarity
-- FROM document_chunks
-- WHERE tenant_id = 'tenant-uuid'
-- ORDER BY embedding <=> '[0.1,0.2,...]'::vector
-- LIMIT 5;
-- ============================================================