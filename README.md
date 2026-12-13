# Kyle Miller's Running Tracker Individual Project

[Live Application - MileMarker](https://run-tracker-project-env.eba-rk8mpu3j.us-east-2.elasticbeanstalk.com/)

[Demo Video - MileMarker](https://drive.google.com/file/d/1k02r-kqFq8_LYBNThoqCkIA66W1Sc5UT/view?usp=drive_link)

### Problem Statement

MileMarker is a running tracker that gives runners a simple and organized way to record their runs and track their progress over time. Many running applications include more features and information than a runner may need, making it difficult to quickly find important information such as distance, time, pace, previous runs, and progress toward goals.

MileMarker allows users to log runs including the date, distance, duration, and notes. Users can view, edit, delete, and filter previous runs while accessing useful information such as pace, total distance, and recent running statistics. Users can also create, edit, and delete running goals and track their progress toward those goals.

MileMarker focuses on providing runners with the information they need without unnecessary features getting in the way. The application also incorporates weather data to provide additional information about running conditions based on the user's ZIP code.

### Project Technologies/Techniques

* Security/Authentication
  * AWS Cognito
  * HTTP Session Management
  * User Authorization
* Database
  * MySQL 8.x
  * Amazon RDS
* ORM Framework
  * Hibernate
  * Generic DAO
  * Hibernate Criteria API
  * JPA Annotations
* Dependency Management
  * Maven
* Web Services
  * Open-Meteo API
  * GeoNames API
  * Jersey Client
  * JAX-RS
  * Jackson
  * RESTful Web Service
* CSS
  * Bootstrap
  * Custom CSS
* Logging
  * Log4j2
* Hosting
  * AWS Elastic Beanstalk
  * Apache Tomcat 9
* Unit Testing
  * JUnit 5
  * Separate MySQL Test Database
  * 69 Automated Tests
* IDE
  * IntelliJ IDEA

### Design

* [User Stories](DesignDocuments/userStories.md)
* [Screen Design](DesignDocuments/Screens.md)

### [Project Plan](ProjectPlan.md)

### Project Progress

* [Weekly Reflection](WeeklyReflection.md)