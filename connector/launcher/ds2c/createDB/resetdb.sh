export DB=${1:-sqlstore0101}
dropdb $DB
createdb $DB
psql  -U postgres $DB -f sqlstore/sqlstore0101.sql