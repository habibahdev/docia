#!/bin/bash
set -e
set -a
source .env.dev.local
set +a
export DOCS_DIR="$PWD/spring-framework"
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=ingest