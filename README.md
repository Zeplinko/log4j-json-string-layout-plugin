# Log4j JSON String Layout

[![Maven Central](https://img.shields.io/maven-central/v/org.zeplinko/log4j-json-string-layout-plugin)](https://central.sonatype.com/artifact/org.zeplinko/log4j-json-string-layout-plugin)
[![License](https://img.shields.io/github/license/Zeplinko/log4j-json-string-layout-plugin)](LICENSE)

Zeplinko Log4j JSON String Layout is a Log4j 2 layout that writes each log event as one line of JSON: the timestamp, level, thread, logger, every thread context (MDC) entry, the message and any stack trace.

It is part of [Zeplinko](https://github.com/Zeplinko), a home for independent open-source projects that share one set of rules for licensing, releases and security.

## Install

The layout is on Maven Central as `org.zeplinko:log4j-json-string-layout-plugin`. The latest release is 1.1.0, and it needs Java 11 or later.

Maven:

```xml
<dependency>
  <groupId>org.zeplinko</groupId>
  <artifactId>log4j-json-string-layout-plugin</artifactId>
  <version>1.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("org.zeplinko:log4j-json-string-layout-plugin:1.1.0")
```

It depends on `log4j-core`, version 2.17.1 at the time of 1.1.0.

## Usage

Put `<Log4jJsonStringLayout/>` inside an appender in `log4j2.xml`:

```xml
<Configuration>
  <Appenders>
    <Console name="Console">
      <Log4jJsonStringLayout/>
    </Console>
  </Appenders>
  <Loggers>
    <Root level="info">
      <AppenderRef ref="Console"/>
    </Root>
  </Loggers>
</Configuration>
```

Log4j finds the layout on its own: the jar carries Log4j's plugin index, so no `packages` attribute is needed.

## Output

With `requestId` in the thread context, `log.info("Order placed")` writes:

```text
{"timestamp":"1796922272236","level":"INFO","thread":"main","logger":"com.example.Orders","requestId":"42","message":"Order placed"}
```

An event with an exception adds its stack trace:

```text
{"timestamp":"1796922272239","level":"ERROR","thread":"main","logger":"com.example.Orders","message":"Payment failed","stackTrace":"java.lang.IllegalStateException: Card declined\n\tat Demo.main(Demo.java:26)\n"}
```

| Field                   | Value                                                      |
| ----------------------- | ---------------------------------------------------------- |
| `timestamp`             | The event time in milliseconds since the epoch             |
| `level`                 | The level, such as `INFO`                                  |
| `thread`                | The thread name                                            |
| `logger`                | The logger name                                            |
| Each thread context key | That entry's value, under its own key                      |
| `message`               | The formatted message                                      |
| `stackTrace`            | The full stack trace, only when the event has an exception |

Every value is written as an escaped JSON string, and each event ends with a newline. Text is encoded in the JVM's default charset.

Thread context keys are written as they are. Don't name one `timestamp`, `level`, `thread`, `logger`, `message` or `stackTrace`: the event would then have two members with that name, and most JSON parsers keep only one of them.

**Upgrading from 1.0.0:** the layout's name changed from `LogJsonStringLayout` to `Log4jJsonStringLayout`, to match its class name. Rename the element in your configuration.

## Documentation

- [API reference](https://javadoc.io/doc/org.zeplinko/log4j-json-string-layout-plugin/1.1.0): the Javadoc for 1.1.0. Each release on Maven Central also ships a Javadoc jar, so your IDE shows it.
- [Releases](https://github.com/Zeplinko/log4j-json-string-layout-plugin/releases): what changed in each version.

## Build from source

The layout is built with the Maven wrapper on JDK 11 or later:

```sh
./mvnw clean package
```

## Contributing

Issues and pull requests are welcome. Read the [contributing guide](https://github.com/Zeplinko/.github/blob/HEAD/CONTRIBUTING.md) first, and open pull requests against `main`.

## Security

Please don't report vulnerabilities in public issues. Use **Security › Report a vulnerability** on this repository, as described in the [security policy](https://github.com/Zeplinko/.github/blob/HEAD/SECURITY.md).

## License

Log4j JSON String Layout is released under the [Apache License 2.0](LICENSE).
