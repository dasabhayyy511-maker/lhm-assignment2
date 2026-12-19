# LHM system: Start Treatment Course (Java)

Assignment 2 for Applied Software Engineering (CP6UA19O), University of West London.
Author: Abhay Das Malikaveettil (33151083).

This project implements the use case **Start Treatment Course** for the LH Medical Company (LHM) case study.
It has 35 source files, 57 JUnit 4 tests and 15 business rules (R1 to R15) written in OCL.

## Folders
- `src/lhm/` : source code (`model`, `notify` for the Bridge pattern, `service`, and `Main.java`)
- `test/lhm/` : JUnit 4 tests (`ModelTest`, `RulesTest`, `IntegrationTest`) and `SeedData`
- `lib/` : `junit-4.13.2.jar` and `hamcrest-core-1.3.jar`
- `ocl.txt` : the OCL statements (R1 to R15, P1 to P5)

## Compile and run (Java 17 or newer)
Linux / macOS:
```
CP=lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar
javac -cp $CP -d out $(find src test -name "*.java")
java -cp out lhm.Main
java -cp out:$CP org.junit.runner.JUnitCore lhm.ModelTest lhm.RulesTest lhm.IntegrationTest
```
Windows (Command Prompt):
```
dir /s /b src\*.java test\*.java > sources.txt
javac -cp "lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d out @sources.txt
java -cp out lhm.Main
java -cp "out;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" org.junit.runner.JUnitCore lhm.ModelTest lhm.RulesTest lhm.IntegrationTest
```
A successful test run ends with `OK (57 tests)`.
