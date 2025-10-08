@echo off
REM Compile all Java files and include all required JARs
javac -cp "lib/mysql-connector-j-9.4.0.jar;jexcelapi/jxl.jar;jcalendar-1.4/lib/jcalendar-1.4.jar;jcalendar-1.4/lib/jgoodies-common-1.2.0.jar;jcalendar-1.4/lib/jgoodies-looks-2.4.1.jar;jdatepicker-1.3.2.jar/jdatepicker-1.3.2.jar" -d out src/*.java
REM Run the Main class with all required JARs
java -cp "out;lib/mysql-connector-j-9.4.0.jar;jexcelapi/jxl.jar;jcalendar-1.4/lib/jcalendar-1.4.jar;jcalendar-1.4/lib/jgoodies-common-1.2.0.jar;jcalendar-1.4/lib/jgoodies-looks-2.4.1.jar;jdatepicker-1.3.2.jar/jdatepicker-1.3.2.jar" Main
