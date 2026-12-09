JUNIT=../junit5.jar

runApplication:
	javac -cp .:$(JUNIT) *.java
	java App

runAllTests:
	javac -cp .:$(JUNIT) *.java
	java -jar $(JUNIT) --class-path . --scan-classpath

clean:
	rm -f *.class
