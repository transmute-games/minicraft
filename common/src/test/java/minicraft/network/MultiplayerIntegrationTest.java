package minicraft.network;

import java.util.function.Supplier;
import org.junit.Assert;
import org.junit.Test;

/**
 * Two in-process clients + server: join, move, dig, pickup, chest, disconnect. Covers the LAN
 * protocol described in docs/multiplayer.md.
 */
public class MultiplayerIntegrationTest {
  /** Only a reply that never comes waits this long, so a busy machine does not fail the test. */
  private static final long REPLY_DEADLINE_MS = 10_000;

  @Test
  public void lanJoinMoveDigPickupChestDisconnect() throws Exception {
    int port = 18225;
    try (GameServer server = new GameServer(port)) {
      server.start();

      try (GameClient a = new GameClient("127.0.0.1", port);
          GameClient b = new GameClient("127.0.0.1", port)) {
        // The server sends the map after INIT, on the joining client's own thread. Each join waits
        // for its map so that no other client's update can overtake it.
        a.login("Alice");
        Assert.assertTrue(a.awaitInit(REPLY_DEADLINE_MS));
        awaitEquals("Alice's rock", 1, () -> a.tile(10, 10));
        b.login("Bob");
        Assert.assertTrue(b.awaitInit(REPLY_DEADLINE_MS));
        awaitEquals("Bob's rock", 1, () -> b.tile(10, 10));

        Assert.assertNotEquals(a.playerId(), b.playerId());

        a.move(12, 14);
        awaitEquals("server x", 12, () -> server.players().get(a.playerId()).x);
        awaitEquals("server y", 14, () -> server.players().get(a.playerId()).y);
        Assert.assertEquals(12, a.x());
        Assert.assertEquals(14, a.y());

        Assert.assertEquals(Integer.valueOf(1), server.tileAt(10, 10));
        a.dig(10, 10);
        awaitEquals("Bob's dug tile", 0, () -> b.tile(10, 10));
        Assert.assertEquals(Integer.valueOf(0), server.tileAt(10, 10));

        a.pickup(3);
        awaitEquals("wood after pickup", 3, a::wood);

        a.chestIn();
        awaitEquals("chest after storing", 1, a::chest);
        awaitEquals("wood after storing", 2, a::wood);

        a.chestOut();
        awaitEquals("chest after taking", 0, a::chest);
        awaitEquals("wood after taking", 3, a::wood);

        int bobId = b.playerId();
        b.disconnect();
        awaitEquals("Bob on the server", false, () -> server.players().containsKey(bobId));
      }
    }
  }

  private static <T> void awaitEquals(String what, T expected, Supplier<T> actual)
      throws InterruptedException {
    long deadline = System.nanoTime() + REPLY_DEADLINE_MS * 1_000_000;
    while (!expected.equals(actual.get()) && System.nanoTime() < deadline) {
      Thread.sleep(5);
    }
    Assert.assertEquals(what, expected, actual.get());
  }
}
