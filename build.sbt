// Newest Scala the Metals debugger (scala-debug-adapter 4.2.13) supports; on 3.8+ breakpoints are ignored.
ThisBuild / scalaVersion := "3.7.4"

lazy val root = project
  .in(file("."))
  .settings(
    name := "aoc26",
    scalacOptions ++= Seq("-deprecation", "-feature", "-Wunused:all")
  )
