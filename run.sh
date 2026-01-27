#!/bin/bash

# simple script to run battlship game from command line

# legacy method
#java -cp core/target/core*.jar battleship.Game

# with maven exec
cd core/
mvn compile exec:java -Dexec.mainClass="battleship.ConsoleGame"