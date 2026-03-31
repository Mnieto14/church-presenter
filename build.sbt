ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.7"

lazy val root = (project in file("."))
  .settings(
    name := "church-presenter",
    libraryDependencies ++= Seq(
      "org.scalafx" %% "scalafx" % "22.0.0-R33",
      "org.openjfx" % "javafx-controls" % "22.0.1",
      "org.openjfx" % "javafx-fxml" % "22.0.1",
      "org.openjfx" % "javafx-graphics" % "22.0.1"
    )
  )
