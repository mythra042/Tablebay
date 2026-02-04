# TableBay - A Timetabling Application Based on Constraint Programming

## Description

**TableBay** is a Spring application designed to collect institution,
curriculum and teacher constraints to build the timetable of a program in a
single platform.

![The logo of TableBay.](logo.png)

## Running the application

To run **TableBay**, you must first export several environment variables to
configure the application:

```bash
export TABLEBAY_SLOTS_PER_DAY=6
export TABLEBAY_ADMIN_USERNAME=admin
export TABLEBAY_ADMIN_PASSWORD=admin
```

Additionnally, you can also modify the `application.yml` file to change the
default configuration of the application, located in the `src/main/resources`
directory.

Then, execute the following command from the application directory to start
the server:

```bash
./gradlew bootRun
```
