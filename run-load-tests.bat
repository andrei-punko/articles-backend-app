echo "Run load tests. Check report at ./load-test/target/gatling/"

cd load-test
mvn gatling:test -Dlogback.configurationFile=src/main/resources/logback-gatling.xml
