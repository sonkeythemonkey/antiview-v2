import java.util.List;
import net.antiview.Sequencer;
import net.antiview.Sequencer.Action;
import net.antiview.SpectatorParser;

public class CoreTest {
    static void eq(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("expected " + expected + " got " + actual);
    }

    static int count(String line) { return SpectatorParser.count(List.of("MergeMC", line)); }

    static Action run(Sequencer s, int ticks, int spectators, Object world) {
        Action last = Action.NONE;
        for (int i = 0; i < ticks; i++) {
            Action a = s.tick(spectators, world);
            if (a != Action.NONE) last = a;
        }
        return last;
    }

    public static void main(String[] args) {
        eq(1, count("Spectators 1"));
        eq(3, count("§b§lSpectators§7: §f3"));
        eq(2, count("ꜱᴘᴇᴄᴛᴀᴛᴏʀꜱ » 2"));
        eq(12, count("👁 Spectators (12)"));
        eq(0, count("Spectators: 0"));
        eq(0, count("Balance 500"));
        eq(-1, SpectatorParser.count(List.of()));

        Object island = new Object(), preview = new Object(), home = new Object();
        Sequencer s = new Sequencer(20, 10, 400, 200, 1);
        eq(Action.NONE, run(s, 5, 0, island));
        eq(Action.SEND_ROLL, s.tick(1, island));          // same tick it appears
        eq(Action.NONE, run(s, 100, 1, island));          // no repeat, no /is before the switch
        eq(Action.NONE, run(s, 19, 0, preview));
        eq(Action.SEND_RETURN, run(s, 2, 0, preview));
        eq(Action.DONE, s.tick(0, home));
        eq(Action.NONE, run(s, 5, 0, home));              // short redraw flicker
        eq(Action.NONE, run(s, 50, 1, home));             // same viewer: nothing
        eq(Action.SEND_ROLL, s.tick(2, home));            // a second viewer joins: fire again

        s = new Sequencer(20, 10, 400, 200, 1);
        s.tick(1, island);
        eq(Action.ROLL_FAILED, run(s, 400, 1, island));
        eq(Action.NONE, run(s, 500, 1, island));          // no spam after failure
        run(s, 10, 0, island);
        eq(Action.SEND_ROLL, s.tick(1, island));          // no cooldown once they left

        s.reset();
        s.tick(1, island);
        run(s, 22, 0, preview);
        eq(Action.SEND_RETURN, run(s, 200, 0, preview));  // one retry
        eq(Action.RETURN_FAILED, run(s, 200, 0, preview));
        System.out.println("All tests passed");
    }
}
