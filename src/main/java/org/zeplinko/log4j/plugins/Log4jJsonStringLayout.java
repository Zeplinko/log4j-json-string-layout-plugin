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

import org.apache.logging.log4j.core.Core;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.layout.AbstractStringLayout;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.util.Map;

@Plugin(name = "Log4jJsonStringLayout", category = Core.CATEGORY_NAME, elementType = Layout.ELEMENT_TYPE, printObject = true)
public class Log4jJsonStringLayout extends AbstractStringLayout {
    private static final String TIMESTAMP = "timestamp";

    public static final String LEVEL = "level";

    public static final String THREAD = "thread";

    public static final String LOGGER = "logger";

    public static final String MESSAGE = "message";

    public static final String STACK_TRACE = "stackTrace";

    protected Log4jJsonStringLayout(Charset charset) {
        super(charset);
    }

    @PluginFactory
    public static Log4jJsonStringLayout createLayout() {
        return new Log4jJsonStringLayout(Charset.defaultCharset());
    }

    @Override
    public String toSerializable(LogEvent event) {
        StringBuilder sb = new StringBuilder(256);
        sb.append('{');

        appendField(sb, TIMESTAMP, String.valueOf(event.getTimeMillis()), false);
        appendField(sb, LEVEL, event.getLevel().name(), true);
        appendField(sb, THREAD, event.getThreadName(), true);
        appendField(sb, LOGGER, event.getLoggerName(), true);

        for (Map.Entry<String, String> e : event.getContextData().toMap().entrySet()) {
            appendField(sb, e.getKey(), e.getValue(), true);
        }

        if (event.getMessage() != null) {
            appendField(sb, MESSAGE, event.getMessage().getFormattedMessage(), true);
        }

        if (event.getThrown() != null) {
            try (StringWriter stringWriter = new StringWriter()) {
                try (PrintWriter printWriter = new PrintWriter(stringWriter, true)) {
                    event.getThrown().printStackTrace(printWriter);
                    appendField(sb, STACK_TRACE, stringWriter.toString(), true);
                }
            } catch (IOException e) {
                appendField(sb, STACK_TRACE, event.getThrown().toString(), true);
            }
        }

        sb.append('}');
        sb.append('\n');
        return sb.toString();
    }

    private static void appendField(StringBuilder sb, String key, String value, boolean commaBefore) {
        if (commaBefore) {
            sb.append(',');
        }
        sb.append('"')
                .append(escape(key))
                .append('"')
                .append(':')
                .append('"')
                .append(escape(value))
                .append('"');
    }

    private static String escape(String s) {
        if (s == null) {
            return null;
        }
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.toString();
    }
}
