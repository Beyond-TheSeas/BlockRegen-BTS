# Script to build BlockRegen targeting Java 8 using JDK 21
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\.maven\apache-maven-3.9.16\bin\mvn.cmd clean package
