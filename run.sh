#!/bin/bash

mvn -f lib clean
mvn -f lib install
mvn -f app clean
mvn -f app install exec:java