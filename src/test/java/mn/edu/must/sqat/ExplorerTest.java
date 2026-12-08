package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private record Event(String label, Consumer<GumballMachine> apply) {}

    private static final List<Event> EVENTS = List.of(
        new Event("insertCoin", GumballMachine::insertCoin),
        new Event("ejectCoin", GumballMachine::ejectCoin),
        new Event("turnCrank", GumballMachine::turnCrank),
        new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void checksAllSequencesThroughDepthFive() {
        var result = new Result();
        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, depth, new ArrayList<>(), result);
            }
        }

        System.out.println("Checked: " + result.checked);
        System.out.println("Violations: " + result.violations);
        System.out.println("Counterexample: " + result.first);
        assertEquals(4095, result.checked);
        assertEquals(0, result.violations, "Invariant violations found");
    }

    private void explore(int initial, int remaining, List<Event> sequence, Result result) {
        if (remaining == 0) {
            var machine = new GumballMachine(initial);
            for (Event event : sequence) {
                event.apply().accept(machine);
            }
            result.check(initial, sequence, machine);
            return;
        }

        for (Event event : EVENTS) {
            sequence.add(event);
            explore(initial, remaining - 1, sequence, result);
            sequence.remove(sequence.size() - 1);
        }
    }

    private static class Result {
        int checked;
        int violations;
        String first = "none";

        void check(int initial, List<Event> sequence, GumballMachine machine) {
            checked++;
            var broken = new ArrayList<String>();
            if (machine.getGumballs() < 0) broken.add("I1");
            if ((machine.getState() == GumballMachine.State.SOLD_OUT)
                    != (machine.getGumballs() == 0)) broken.add("I2");
            if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
                broken.add("I3");
            }

            if (!broken.isEmpty()) {
                violations++;
                if (violations == 1) {
                    first = "initial=" + initial + ", events="
                        + sequence.stream().map(Event::label).toList()
                        + ", broken=" + broken;
                }
            }
        }
    }
}
