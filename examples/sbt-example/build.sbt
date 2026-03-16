ThisBuild / scalaVersion := "2.13.12"

resolvers += "internal" at "http://localhost:8080/repo"

libraryDependencies += "com.example" % "auth-lib" % "1.0.0"
