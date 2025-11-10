/*
   Copyright 2024 Zeplinko

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
package org.zeplinko.log4j.plugins;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.datafaker.Faker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.message.FormattedMessage;
import org.apache.logging.log4j.util.SortedArrayStringMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class Log4jJsonStringLayoutTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Faker faker = new Faker();

    @Test
    void nullabilityTest() {
        Log4jLogEvent logEvent = Log4jLogEvent.newBuilder()
                .setLevel(null)
                .setThreadName(null)
                .setLoggerName(null)
                .setContextData(null)
                .setMessage(null)
                .setThrown(null)
                .build();
        Log4jJsonStringLayout layout = Log4jJsonStringLayout.createLayout();
        String logString = layout.toSerializable(logEvent);
        System.out.println(logString);
        Assertions.assertDoesNotThrow(() -> objectMapper.readTree(logString));
    }

    @RepeatedTest(5000)
    void randomValueTest() {
        SortedArrayStringMap contextData = new SortedArrayStringMap();
        contextData.putValue("randomUnicodeValue", getRandomUnicodeString());
        contextData.putValue("id", faker.code().asin());
        Log4jLogEvent logEvent = Log4jLogEvent.newBuilder()
                .setLevel(faker.options().option(Level.values()))
                .setThreadName(faker.name().fullName())
                .setLoggerName(faker.funnyName().name())
                .setContextData(contextData)
                .setMessage(new FormattedMessage(faker.lorem().sentence()))
                .setThrown(null)
                .build();
        Log4jJsonStringLayout layout = Log4jJsonStringLayout.createLayout();
        String logString = layout.toSerializable(logEvent);
        System.out.println(logString);
        Assertions.assertDoesNotThrow(() -> objectMapper.readTree(logString));
    }

    @RepeatedTest(5000)
    void randomValueTestWithException() {
        SortedArrayStringMap contextData = new SortedArrayStringMap();
        contextData.putValue("randomUnicodeValue", getRandomUnicodeString());
        contextData.putValue("id", faker.code().asin());
        Log4jLogEvent logEvent = Log4jLogEvent.newBuilder()
                .setLevel(faker.options().option(Level.values()))
                .setThreadName(faker.name().fullName())
                .setLoggerName(faker.funnyName().name())
                .setContextData(contextData)
                .setMessage(new FormattedMessage(faker.lorem().sentence()))
                .setThrown(new IllegalArgumentException())
                .build();
        Log4jJsonStringLayout layout = Log4jJsonStringLayout.createLayout();
        String logString = layout.toSerializable(logEvent);
        System.out.println(logString);
        Assertions.assertDoesNotThrow(() -> objectMapper.readTree(logString));
    }

    private String getRandomUnicodeString() {
        int numberOfChars = faker.random().nextInt(8, 64);
        StringBuilder unicodeString = new StringBuilder();
        for (int i = 0; i < numberOfChars; i++) {
            unicodeString.append((char) faker.random().nextInt(65536));
        }
        unicodeString.append('"');
        unicodeString.append('\\');
        unicodeString.append('\n');
        unicodeString.append('\r');
        unicodeString.append('\t');
        unicodeString.append('\b');
        unicodeString.append('\f');
        unicodeString.append((char) 0x1e);
        unicodeString.append((char) 0x1f);
        unicodeString.append((char) 0x20);
        unicodeString.append((char) 0x21);
        unicodeString.append('a');
        return unicodeString.toString();
    }
}
