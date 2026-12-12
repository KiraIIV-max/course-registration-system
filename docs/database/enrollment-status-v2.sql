-- PostgreSQL migration for existing enrollment databases. No data is deleted.
BEGIN;
LOCK TABLE public.enrollments IN ACCESS EXCLUSIVE MODE;
DO $$
DECLARE item record;
BEGIN
    FOR item IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'public.enrollments'::regclass
          AND contype = 'c'
          AND conkey = ARRAY[(SELECT attnum FROM pg_attribute
                    WHERE attrelid = 'public.enrollments'::regclass AND attname = 'status')]::smallint[]
          AND pg_get_constraintdef(oid) LIKE '%PENDING%'
          AND pg_get_constraintdef(oid) LIKE '%ENROLLED%'
          AND pg_get_constraintdef(oid) LIKE '%WITHDRAWING%'
    LOOP
        EXECUTE format('ALTER TABLE public.enrollments DROP CONSTRAINT %I', item.conname);
    END LOOP;
END $$;
ALTER TABLE public.enrollments ADD CONSTRAINT ck_enrollment_status_allowed
    CHECK (status IN ('REQUESTED', 'PENDING', 'ENROLLED', 'REJECTED', 'WITHDRAWING'));
COMMIT;
