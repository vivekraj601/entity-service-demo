ALTER TABLE books ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation ON books
    USING (tenant_id::text = current_setting('app.tenant_id', true));

-- Sample book entries
INSERT INTO books (id, created_at, updated_at, created_by, tenant_id, entity_id, entity_type, title, author, isbn)
VALUES
    (gen_random_uuid(), NOW(), NOW(), 'system', 'tenant1', NULL, NULL, 'The Great Gatsby', 'F. Scott Fitzgerald', '978-0-7432-7356-5'),
    (gen_random_uuid(), NOW(), NOW(), 'system', 'tenant1', NULL, NULL, 'To Kill a Mockingbird', 'Harper Lee', '978-0-06-112008-4'),
    (gen_random_uuid(), NOW(), NOW(), 'system', 'tenant1', NULL, NULL, '1984', 'George Orwell', '978-0-452-28423-4'),
    (gen_random_uuid(), NOW(), NOW(), 'system', 'tenant2', NULL, NULL, 'Pride and Prejudice', 'Jane Austen', '978-0-14-143951-8'),
    (gen_random_uuid(), NOW(), NOW(), 'system', 'tenant2', NULL, NULL, 'The Catcher in the Rye', 'J.D. Salinger', '978-0-316-76948-0');
