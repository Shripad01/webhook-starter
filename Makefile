APP_JAR=target/webhook-starter-0.0.1-SNAPSHOT.jar

.PHONY: build run clean

build:
	mvn clean package

run: build
	java -jar $(APP_JAR)

clean:
	mvn clean
