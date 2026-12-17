plugins {
  kotlin("jvm") version libs.versions.kotlin
  alias(libs.plugins.ktor)
  alias(libs.plugins.kotlin.plugin.serialization)
  alias(libs.plugins.ktfmt)
  alias(libs.plugins.version.catalog.update)
}

group = "no.nav.sosialhjelp"

version = "1.0.0"

buildscript {
  dependencies {
    constraints {
      // Midlertidig rettelse for Log4j i Ktor-pluginens byggclasspath via Shadow.
      // Fjern når Ktor gir Log4j Core og API 2.25.5 eller nyere uten disse constraintene.
      add("classpath", "org.apache.logging.log4j:log4j-core:2.25.5") {
        because("CVE-2025-68161 and CVE-2026-34477 through CVE-2026-34480")
      }
      add("classpath", "org.apache.logging.log4j:log4j-api:2.25.5") {
        because("CVE-2026-49844")
      }
    }
    classpath("org.codehaus.plexus:plexus-utils:4.3.0") {
      because("Vulnerability GHSA-6fmv-xxpf-w3cw / CVE-2025-67030")
    }
    classpath(enforcedPlatform("com.fasterxml.jackson:jackson-bom:2.23.1"))
    classpath("org.apache.httpcomponents.client5:httpclient5:5.6.6")
  }
}

application {
  mainClass.set("no.nav.sosialhjelp.ApplicationKt")

  val isDevelopment: Boolean = project.ext.has("development")
  applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories { mavenCentral() }

kotlin { jvmToolchain(25) }

tasks {
  val installPreCommitHook =
      register("installPreCommitHook", Copy::class) {
        from(File(rootProject.rootDir, "scripts/pre-commit"))
        into(File(rootProject.rootDir, ".git/hooks"))
        filePermissions {
          user {
            read = true
            write = true
            execute = true
          }
        }
        dirPermissions {
          user {
            read = true
            write = true
          }
        }
      }

  withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> { dependsOn(installPreCommitHook) }
}

dependencies {
  constraints {
    implementation("org.apache.httpcomponents.client5:httpclient5") {
      version { strictly("5.6.4") }
      because("Vulnerability CVE-2026-54428 and CVE-2026-54399")
    }
  }

  // pga sårbarheter i jackson
  implementation(enforcedPlatform("tools.jackson:jackson-bom:3.3.0"))

  implementation(libs.coroutines.core)

  implementation(libs.bundles.ktor.server)

  implementation(libs.bundles.ktor.client)

  implementation(libs.bundles.kgraphql)

  implementation(libs.ktor.serialization.gson)

  implementation(libs.logback)

  runtimeOnly(libs.logstash)

  implementation(libs.nimbus)
  implementation(libs.micrometer)

  testImplementation(libs.ktor.test)
  testImplementation(libs.kotlin.test)
}
