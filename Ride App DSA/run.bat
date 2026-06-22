@echo off
javac -cp ".;sqlite-jdbc-3.53.2.0.jar" Database.java RideBookingSystem.java
java -cp ".;sqlite-jdbc-3.53.2.0.jar" RideBookingSystem
pause
