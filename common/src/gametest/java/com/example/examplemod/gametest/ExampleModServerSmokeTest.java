package com.example.examplemod.gametest;

import me.roundaround.allay.api.gametest.ServerGameTest;
import me.roundaround.trove.gametest.ServerSmokeTest;

/**
 * Asserts the dedicated server boots, ticks, and never loads a Minecraft client
 * class — the automated form of the manual dedicated-server crash sweep. The
 * baseline in {@link ServerSmokeTest} is the whole test; a consumer opts in by
 * declaring this subclass, because Allay's scan only sees its own gametest sources.
 */
@ServerGameTest
public class ExampleModServerSmokeTest extends ServerSmokeTest {
}
