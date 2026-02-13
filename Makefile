.PHONY: debug run test clean all

all: clean test run

run:
	./mvnw spring-boot:run

test:
	./mvnw test

clean:
	./mvnw clean

debug:
	./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
