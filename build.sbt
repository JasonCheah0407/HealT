ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "introtosclafx",

    libraryDependencies ++= {
      val osName = System.getProperty("os.name") match {
        case n if n.startsWith("Linux")   => "linux"
        case n if n.startsWith("Mac")     => "mac"
        case n if n.startsWith("Windows") => "win"
        case _                            => throw new Exception("Unknown platform!")
      }

      // JavaFX dependencies
      val javafxModules = Seq("base", "controls", "fxml", "graphics", "media", "swing", "web")
      val javafxDeps = javafxModules.map(m => "org.openjfx" % s"javafx-$m" % "23.0.1" classifier osName)

      // Other dependencies
      val otherDeps = Seq(
        "org.scalafx" %% "scalafx" % "21.0.0-R32",
        "com.lihaoyi" %% "requests" % "0.8.0",        // For HTTP API calls
        "com.lihaoyi" %% "ujson" % "3.1.0",           // For JSON parsing
        "mysql" % "mysql-connector-java" % "8.0.33",  // MySQL connector
        "com.typesafe.play" %% "play-json" % "2.10.0-RC5",
        "org.json" % "json" % "20240303",
        "org.xerial" % "sqlite-jdbc" % "3.45.2.0",
        "org.slf4j" % "slf4j-simple" % "2.0.9"
      )

      javafxDeps ++ otherDeps
    }
  )
