-- A executer dans la base gestion_achat, apres 02_tables.sql.

-- Le journal d'audit n'est pas modifiable.
CREATE FUNCTION interdire_modification_audit() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Le journal d''audit n''est pas modifiable';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_journal_audit_immuable
    BEFORE UPDATE OR DELETE OR TRUNCATE ON journal_audit
    FOR EACH STATEMENT EXECUTE FUNCTION interdire_modification_audit();

