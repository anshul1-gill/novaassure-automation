FROM maven:3.9-eclipse-temurin-17

WORKDIR /workspace

# curl is used by docker/run-tests.sh to wait for Selenium.
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/*

# Cache dependencies early for faster builds.
COPY pom.xml /workspace/pom.xml
COPY testng-all.xml testng-api.xml testng-ui.xml /workspace/
RUN mvn -q -DskipTests test || true

COPY src /workspace/src
COPY docs /workspace/docs
COPY docker /workspace/docker
COPY README.md /workspace/README.md

RUN chmod +x /workspace/docker/run-tests.sh

CMD ["/workspace/docker/run-tests.sh"]

