#!/bin/sh
set -eu

count="$(psql -v ON_ERROR_STOP=1 -Atqc "
  SELECT count(*)
  FROM pg_catalog.pg_tables
  WHERE schemaname = 'public'
    AND tablename IN (
      'manufacturer', 'equipment_category', 'equipment_model',
      'tractor_spec', 'combine_spec', 'attachment_spec',
      'operation_type', 'crop', 'equipment_capability',
      'catalog_source', 'catalog_offer'
    )
")"

case "$count" in
  0)
    echo 'Empty catalog detected. Creating schema...'
    psql -v ON_ERROR_STOP=1 -f /sql/rshb_catalog_tables_final.sql
    ;;
  11)
    echo 'All 11 catalog tables already exist. Leaving schema unchanged.'
    ;;
  *)
    echo "ERROR: Found $count out of 11 expected tables. Refusing to alter a partial schema." >&2
    exit 1
    ;;
esac
