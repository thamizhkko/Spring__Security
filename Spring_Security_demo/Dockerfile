# Step 1: Use OpenJDK 17 base image
FROM openjdk:17-jdk-slim

# Step 2: Set working directory inside container
WORKDIR /app

# Step 3: Copy pom.xml and download dependencies
COPY pom.xml ./
RUN apt-get update && apt-get install -y maven \
    && mvn dependency:go-offline -B

# Step 4: Copy all project files into container
COPY . .

# Step 5: Package the Spring Boot app (skip tests for faster build)
RUN mvn clean package -DskipTests

# Step 6: Expose port your app runs on (8081 for this project)
EXPOSE 8081

# Step 7: Run the app using the generated JAR
CMD ["java", "-jar", "target/Spring_Security_demo-0.0.1-SNAPSHOT.jar"]
