package io.github.term4.cuttlefish;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.term4.cuttlefish.rule.Rule;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextTest {

    @Test
    void everythingHasAName() throws IOException {
        JsonObject text;
        try (var in = getClass().getResourceAsStream("/assets/cuttlefish/lang/en_us.json")) {
            text = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        // a rule that drives a look may go by the look's name
        Stream<String> rules = Stream.of(Rule.values()).flatMap(rule -> rule.look() == null ? Stream.of("rule." + rule.id()) : Stream.of("rule." + rule.id() + ".hint"));
        Stream<String> settings = Stream.of(Setting.values()).flatMap(s -> Stream.of(s.id(), s.id() + ".hint"));
        assertEquals(List.of(), Stream.concat(rules, settings).filter(key -> !text.has("cuttlefish." + key)).toList());
    }
}
