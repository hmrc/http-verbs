import sbt._

object LibDependencies {

  val play30Version      = "3.0.12"
  val jacksonCoreVersion = "2.14.3"
  val scalaTestVersion   = "3.2.20"
  val wiremockVersion    = "4.0.0-beta.44"
  val flexmarkAllVersion = "0.64.8"

  // Dependencies for http-verbs-common and http-verbs-play-xxx modules
  def coreCompileCommon(scalaVersion: String) = Seq(
    "uk.gov.hmrc"                 %% "mdc"            % "0.5.0",
    "com.typesafe"                %  "config"         % "1.4.10",
    "com.softwaremill.sttp.model" %% "core"           % "1.8.2",    // latest compatible with Scala 3.3.x
    "dev.zio"                     %% "izumi-reflect"  % "3.0.11"
  ) 
 
  val coreCompilePlay30 = Seq(
    "org.playframework" %% "play-json"   % "3.0.6", // version provided by play30Version
    "org.slf4j"         %  "slf4j-api"   % "2.0.20",
    "org.playframework" %% "play-ahc-ws" % play30Version
  ) 
 
  def coreTestCommon = Seq(
    "org.scalatest"         %% "scalatest"        % scalaTestVersion    % Test,
    "org.scalatestplus"     %% "scalacheck-1-18"  % "3.2.19.0"          % Test,
    "com.vladsch.flexmark"  %  "flexmark-all"     % flexmarkAllVersion  % Test,
    "org.scalatestplus"     %% "mockito-5-23"     % "3.2.20.0"          % Test
  )          
 
  val coreTestPlay30 = Seq(
    "org.playframework"       %% "play-test"            % play30Version   % Test,
    "ch.qos.logback"          %  "logback-classic"      % "1.6.8"         % Test,
    "org.wiremock"            %  "wiremock-standalone"  % wiremockVersion % Test,
    "org.slf4j"               %  "slf4j-simple"         % "2.0.20"        % Test
  )   
  
  val testCompilePlay30 = Seq(
    "org.scalatest"           %% "scalatest"            % scalaTestVersion,
    "org.wiremock"            %  "wiremock-standalone"  % wiremockVersion,
    "com.vladsch.flexmark"    %  "flexmark-all"         % flexmarkAllVersion  % Test
  )
}
