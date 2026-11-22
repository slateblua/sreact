import com.slateblua.ExplicitMidpoint;
import com.slateblua.ReactionSimulation;
import com.slateblua.simulation.KmcSimulationResult;
import com.slateblua.state.State;

public class ProgramEntry {
    public static void main(String[] args) {
        final State initial = State.zeros(3);

        initial.addFlat(0, 100);
        initial.addFlat(1, 50);
        initial.addFlat(2, 10);

        final ReactionSimulation simulation = new ReactionSimulation(
                0.01,  // alpha
                0.1,   // betaX
                0.05,  // betaY
                0.01,  // deltaX
                0.01,  // deltaY
                0.01   // deltaZ
        );

        // Kinetic Monte Carlo
        final KmcSimulationResult kmc = simulation.runKmcUntilTime(initial, 100.0);

        final ExplicitMidpoint explicitMidpoint = new ExplicitMidpoint(
                0.01,  // alpha
                0.1,   // betaX
                0.05,  // betaY
                0.01,  // deltaX
                0.01,  // deltaY
                0.01   // deltaZ
        );

        // Explicit midpoint (one step)
        final State midpointResult = explicitMidpoint.midpointStep(initial, 0.01);
    }
}
