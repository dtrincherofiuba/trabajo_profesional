 mvn install:install-file -Dfile=opencv-480.jar -DgroupId=org.openvcv -DartifactId=opencv -Dversion=4.8.0 -Dpackaging=jar

 cp opencv-480.dylib /Library/Java/Extensions 
 sudo chmod +r /Library/Java/Extensions/libopencv_java490.dylib

restar machine

  -DOPENCV_JAVA_TARGET_VERSION=1.8


  https://github.com/orgs/Homebrew/discussions/4286
  HOMEBREW_NO_INSTALL_FROM_API = 1