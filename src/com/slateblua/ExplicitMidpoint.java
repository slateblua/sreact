package com.slateblua;

import com.slateblua.lib.state.State;

public class ExplicitMidpoint {
    private final double alpha;
    private final double betaX;
    private final double betaY;
    private final double deltaX;
    private final double deltaY;
    private final double deltaZ;

    public ExplicitMidpoint(
            double alpha,
            double betaX,
            double betaY,
            double deltaX,
            double deltaY,
            double deltaZ
    ) {
        this.alpha = alpha;
        this.betaX = betaX;
        this.betaY = betaY;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
    }

    private State derivative(State state) {
        double x = state.getFlat(0);
        double y = state.getFlat(1);
        double z = state.getFlat(2);

        State result = State.zeros(state.shape());

        result.addFlat(0, betaX * z - deltaX * x);

        result.addFlat(1,
                -alpha * x * y
                        + betaX * z
                        + 2.0 * betaY * z
                        - deltaY * y
        );

        result.addFlat(2,
                alpha * x * y
                        - betaX * z
                        - betaY * z
                        - deltaZ * z
        );

        return result;
    }

    public State midpointStep(State state, double h) {
        // First slope
        State k1 = derivative(state);

        // Midpoint state
        State midpoint = state.copy();

        for (int i = 0; i < state.size(); i++) {
            midpoint.addFlat(i, h * k1.getFlat(i) / 2.0);
        }

        // Second slope
        State k2 = derivative(midpoint);

        // Final state
        State next = state.copy();

        for (int i = 0; i < state.size(); i++) {
            next.addFlat(i, h * k2.getFlat(i));
        }

        return next;
    }
}
