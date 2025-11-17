#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    SELECT 'CREATE DATABASE rippler' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'rippler')\gexec
    SELECT 'CREATE DATABASE rippler_auth' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'rippler_auth')\gexec
    SELECT 'CREATE DATABASE rippler_audit' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'rippler_audit')\gexec
    SELECT 'CREATE DATABASE rippler_keycloak' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'rippler_keycloak')\gexec
    GRANT ALL PRIVILEGES ON DATABASE rippler TO rippler;
    GRANT ALL PRIVILEGES ON DATABASE rippler_auth TO rippler;
    GRANT ALL PRIVILEGES ON DATABASE rippler_audit TO rippler;
    GRANT ALL PRIVILEGES ON DATABASE rippler_keycloak TO rippler;
EOSQL

echo "Databases created successfully"

