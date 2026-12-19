LHM system - Assignment 2 (for your own use; the submission is the single PDF)
macOS / Linux:
  CP=lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar
  javac -cp $CP -d out $(find src test -name "*.java")
  java -cp out lhm.Main
  java -cp out:$CP org.junit.runner.JUnitCore lhm.ModelTest lhm.RulesTest lhm.IntegrationTest
Windows:
  dir /s /b src\*.java test\*.java > sources.txt
  javac -cp "lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d out @sources.txt
  java -cp out lhm.Main
  java -cp "out;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" org.junit.runner.JUnitCore lhm.ModelTest lhm.RulesTest lhm.IntegrationTest
