> **Unofficial Maintenance Fork Notice (`5.3.x-security-jdk25`)**
>
> 本仓库为基于官方开源最终版 `Spring Framework 5.3.39`（Apache License 2.0）的非官方个人维护分支（与 Broadcom / Spring 官方团队无关），按 Apache 2.0 协议的 `"AS IS"` 条款开源提供：
> - 支持在 **JDK 25 + Gradle 9.2.1** 下构建，产物保持 **Java 8 字节码兼容**（`targetCompatibility = 1.8`）；
> - 从开源上游 `6.x` / `7.x` 回溯移植了 `5.3.39` 受影响的 **55 个 CVE 安全补丁**，详见 [VULNERABILITIES_5.3.39.md](VULNERABILITIES_5.3.39.md)；
> - 预编译 JAR 与校验文件见 [Release `5.3.51-unofficial-20261208`](https://github.com/RuyimgByCN/spring-framework/releases/tag/5.3.51-unofficial-20261208)（版本号前缀对齐商业支持 `5.3.51` 的公开 CVE 修复基线，非官方商业构建）。
> - This is an **unofficial fork** of `Spring Framework 5.3.39` with JDK 25 build support and 55 open-source security backports from upstream `6.x`/`7.x`. It is not affiliated with or endorsed by Broadcom / VMware / the Spring team and is provided on an `"AS IS"` basis under Apache License 2.0.

---

# <img src="framework-docs/src/docs/spring-framework.png" width="80" height="80"> Spring Framework [![Build Status](https://github.com/spring-projects/spring-framework/actions/workflows/build-and-deploy-snapshot.yml/badge.svg?branch=5.3.x)](https://github.com/spring-projects/spring-framework/actions/workflows/build-and-deploy-snapshot.yml?query=branch%3A5.3.x) [![Revved up by Develocity](https://img.shields.io/badge/Revved%20up%20by-Develocity-06A0CE?logo=Gradle&labelColor=02303A)](https://ge.spring.io/scans?search.rootProjectNames=spring)

This is the home of the Spring Framework: the foundation for all [Spring projects](https://spring.io/projects). Collectively the Spring Framework and the family of Spring projects are often referred to simply as "Spring". 

Spring provides everything required beyond the Java programming language for creating enterprise applications for a wide range of scenarios and architectures. Please read the [Overview](https://docs.spring.io/spring/docs/current/spring-framework-reference/overview.html#spring-introduction) section as reference for a more complete introduction.

## Code of Conduct

This project is governed by the [Spring Code of Conduct](CODE_OF_CONDUCT.adoc). By participating, you are expected to uphold this code of conduct. Please report unacceptable behavior to spring-code-of-conduct@pivotal.io.

## Access to Binaries

For access to artifacts or a distribution zip, see the [Spring Framework Artifacts](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-Artifacts) wiki page.

## Documentation

The Spring Framework maintains reference documentation ([published](https://docs.spring.io/spring-framework/docs/current/spring-framework-reference/) and [source](src/docs/asciidoc)), GitHub [wiki pages](https://github.com/spring-projects/spring-framework/wiki), and an
[API reference](https://docs.spring.io/spring-framework/docs/current/javadoc-api/). There are also [guides and tutorials](https://spring.io/guides) across Spring projects.

## Micro-Benchmarks

See the [Micro-Benchmarks](https://github.com/spring-projects/spring-framework/wiki/Micro-Benchmarks) wiki page.

## Build from Source

See the [Build from Source](https://github.com/spring-projects/spring-framework/wiki/Build-from-Source) wiki page and the [CONTRIBUTING.md](CONTRIBUTING.md) file.

## Continuous Integration Builds

Information regarding CI builds can be found in the [Spring Framework Concourse pipeline](ci/README.adoc) documentation.

## Stay in Touch

Follow [@SpringCentral](https://twitter.com/springcentral), [@SpringFramework](https://twitter.com/springframework), and its [team members](https://twitter.com/springframework/lists/team/members) on Twitter. In-depth articles can be found at [The Spring Blog](https://spring.io/blog/), and releases are announced via our [news feed](https://spring.io/blog/category/news).

## License

The Spring Framework is released under version 2.0 of the [Apache License](https://www.apache.org/licenses/LICENSE-2.0).
