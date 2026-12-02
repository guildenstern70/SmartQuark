## SmartQuark

[![Codacy Badge](https://app.codacy.com/project/badge/Grade/8b6c1766de094783827f508e9aedf355)](https://www.codacy.com/gh/guildenstern70/SmartQuark/dashboard?utm_source=github.com&amp;utm_medium=referral&amp;utm_content=guildenstern70/SmartQuark&amp;utm_campaign=Badge_Grade)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A template project featuring **Quarkus 4** and **Quarkus Data** written in **Kotlin**.
Looking for the Java version? Check out the [Java Edition](https://github.com/guildenstern70/SmartQuarkJava)

### Tech Stack

- **Quarkus 4** (`4.0.1`) with **Kotlin 2.4** and **Java 25**
- **Quarkus Data** (`quarkus-data-hibernate` / Jakarta Data repositories with Hibernate ORM and `hibernate-processor`)
- **Quarkus REST** & **Jackson** (`jackson-module-kotlin`)
- **SmallRye GraphQL** with GraphiQL UI (`/q/graphql-ui/`)
- **OpenAPI** documented with **Scalar** (`/scalar`)
- **Qute** server-side HTML templates
- **Hibernate Validator** for Jakarta Bean Validation
- **SmallRye Health** & **Micrometer Prometheus** metrics (`/q/health-ui`, `/q/metrics`)
- **PostgreSQL** (runtime / Quarkus Dev Services) and **H2** (testing)

![screenshot.png](screenshot.png)

### Development mode

    gradle quarkusDev

This project makes use of Quarkus Dev Services, that allow you to run a Postgres database in a container.
To run the project and the database, you need to have Docker or Podman installed and running.
There is also a Dev UI, which is available in dev mode only at http://localhost:8080/q/dev/

### Packaging and running the application

The application can be packaged using 

    gradle quarkusBuild -Dquarkus.package.type=uber-jar

It produces the `smartquark-[version]-runner.jar` file in the `build` directory. Run with

    java -jar smartquark-[version]-runner.jar

### Creating and running in a Java Container

    gradle quarkusBuild
    docker build -f src/main/docker/Dockerfile.jvm -t guildenstern70/smartquarkus .
    docker run -i --rm -p 8080:8080 -p 5005:5005 -e JAVA_ENABLE_DEBUG="true" guildenstern70/smartquarkus

### Creating a native executable

It is recommended to create an external Postgres database and specify its coordinates as 
environment variables, as shown in 'run-native-example.sh' script. 

First, download and install GraalVM CE Java 25.

Install native extensions

    cd /Library/Java/JavaVirtualMachines/graalvm-25.jdk/Contents/Home/bin
    ./gu install native-image

Now, you can create a native executable using: `./build-native`.
You can then execute your native executable with `run-native.sh` script.

### Creating a container 

Build Docker image using

    docker build --platform linux/amd64 -f src/main/docker/Dockerfile.jvm -t guildenstern70/smart-quark .

You can test it with

    docker run -i --rm -p 8080:8080 guildenstern70/smart-quark

### Creating a container with native executable

Unless you are using the same Linux OS of the target deployment machine, if you need to
deploy in Docker, you need also to "build" in Docker. Doing so, Docker requires a lot of resources.

Be sure to have Docker with at least 8 GB and 6 CPUs.

Also, you may adjust the XMX JVM value in 

    quarkus.native.native-image-xmx

property (application.yaml). This value should never be < 4g.

Prepare a Linux runnable exec and store in /build/smartquark-[version]-runner running a command
like:

    ./build-docker-native-example.sh

This command prepares also a specific Dockerfile inside 

    src/main/docker

To build the Docker image:
 
    docker build -f src/main/docker/Dockerfile.native -t guildenstern70/smart-quark .

To run it:

    ./run-docker-native

(the above script calls an environment file to pass needed environment variables)

### Kotlin Version

Note that the Kotlin runtime version should meet the Quarkus-Kotlin plugin Kotlin version

    gradle dependencies | grep kotlin

### FAQ

Q: I am getting an error like "Unable to find datasource '<default>' for persistence unit '<default>'".
A: You must have a running Docker or Podman instance, as the project relies on Quarkus Dev Services to run a Postgres database in a container. 
   Make sure Docker or Podman is installed and running on your machine.


