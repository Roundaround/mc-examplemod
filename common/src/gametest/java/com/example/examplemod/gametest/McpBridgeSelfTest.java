package com.example.examplemod.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.GameTestAssertionException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;

/**
 * Calls the harness's own MCP endpoint over loopback (Trove 1.8.0): a screenshot must come back as a PNG
 * and describe_screen must report the screen this test opened. Only meaningful in an MCP-armed run
 * ({@code ./gradlew :fabric:runClientGameTests -Pallay.mcp}); otherwise it passes without calling anything.
 */
@ClientGameTest
public class McpBridgeSelfTest implements ClientTest {
  private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

  @Override
  public void runTest(ClientTestContext context) {
    if (!"true".equals(System.getProperty("trove.mcp.enabled"))) {
      System.out.println("[examplemod] MCP bridge not armed; run with -Pallay.mcp to exercise it");
      return;
    }
    try {
      JsonObject endpoint = JsonParser.parseString(
          Files.readString(Path.of(System.getProperty("trove.mcp.dir")).resolve("endpoint.json"))).getAsJsonObject();
      String token = Files.readString(Path.of(System.getProperty("trove.mcp.tokenFile"))).trim();
      URI uri = URI.create(endpoint.get("url").getAsString());
      HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

      JsonObject shot = call(http, uri, token, "screenshot", "{\"max_width\":320}");
      byte[] png = Base64.getDecoder().decode(shot.getAsJsonArray("content").get(1).getAsJsonObject().get("data").getAsString());
      for (int i = 0; i < PNG_SIGNATURE.length; i++) {
        if (png[i] != PNG_SIGNATURE[i]) {
          throw new GameTestAssertionException("screenshot did not return a PNG");
        }
      }

      context.setScreen(() -> new net.minecraft.client.gui.screens.options.OptionsScreen(null, context.minecraft().options, false));
      context.waitTicks(2);
      JsonObject described = call(http, uri, token, "describe_screen", "{}").getAsJsonObject("structuredContent");
      if (!"OptionsScreen".equals(described.get("screen").getAsString()) || described.getAsJsonArray("widgets").isEmpty()) {
        throw new GameTestAssertionException("describe_screen did not describe the options screen: " + described);
      }
    } catch (java.io.IOException | InterruptedException e) {
      throw new GameTestAssertionException("calling the MCP bridge failed: " + e, e);
    }
  }

  private static JsonObject call(HttpClient http, URI uri, String token, String tool, String arguments)
      throws java.io.IOException, InterruptedException {
    String body = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\"" + tool
        + "\",\"arguments\":" + arguments + "}}";
    HttpResponse<String> response = http.send(HttpRequest.newBuilder(uri)
            .header("Authorization", "Bearer " + token)
            .header("Content-Type", "application/json")
            .header("MCP-Protocol-Version", "2025-11-25")
            .timeout(Duration.ofSeconds(60))
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build(),
        HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) {
      throw new GameTestAssertionException(tool + " returned HTTP " + response.statusCode());
    }
    JsonObject result = JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonObject("result");
    if (result == null || result.get("isError").getAsBoolean()) {
      throw new GameTestAssertionException(tool + " failed: " + response.body());
    }
    return result;
  }
}
