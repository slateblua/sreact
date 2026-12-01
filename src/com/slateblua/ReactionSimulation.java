package com.slateblua;

import com.slateblua.lib.simulation.AbstractSimulation;
import com.slateblua.lib.state.State;

import java.util.random.RandomGenerator;

public class ReactionSimulation extends AbstractSimulation {

    private final double alpha;
    private final double betaX;
    private final double betaY;
    private final double deltaX;
    private final double deltaY;
    private final double deltaZ;

    public ReactionSimulation(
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

    public ReactionSimulation(
            RandomGenerator random,
            double alpha,
            double betaX,
            double betaY,
            double deltaX,
            double deltaY,
            double deltaZ
    ) {
        super(random);
        this.alpha = alpha;
        this.betaX = betaX;
        this.betaY = betaY;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
    }

    @Override
    public State generateRandomNextState(State state) {
        int x = (int) state.getFlat(0);
        int y = (int) state.getFlat(1);
        int z = (int) state.getFlat(2);

        State next = state.copy();

        switch (random.nextInt(6)) {
            case 0 -> {
                if (y > 0) {
                    next.addFlat(1, -1);
                    next.addFlat(2, 1);
                }
            }
            case 1 -> {
                if (z > 0) {
                    next.addFlat(0, 1);
                    next.addFlat(1, 1);
                    next.addFlat(2, -1);
                }
            }
            case 2 -> {
                if (z > 0) {
                    next.addFlat(1, 2);
                    next.addFlat(2, -1);
                }
            }
            case 3 -> {
                if (x > 0) {
                    next.addFlat(0, -1);
                }
            }
            case 4 -> {
                if (y > 0) {
                    next.addFlat(1, -1);
                }
            }
            case 5 -> {
                if (z > 0) {
                    next.addFlat(2, -1);
                }
            }
        }

        return next;
    }

    @Override
    protected double transitionRate(State current, State candidate) {
        int dx = (int) (candidate.getFlat(0) - current.getFlat(0));
        int dy = (int) (candidate.getFlat(1) - current.getFlat(1));
        int dz = (int) (candidate.getFlat(2) - current.getFlat(2));

        if (dx == 0 && dy == -1 && dz == 1)
            return alpha * current.getFlat(0) * current.getFlat(1);

        if (dx == 1 && dy == 1 && dz == -1)
            return betaX * current.getFlat(2);

        if (dx == 0 && dy == 2 && dz == -1)
            return betaY * current.getFlat(2);

        if (dx == -1 && dy == 0 && dz == 0)
            return deltaX * current.getFlat(0);

        if (dx == 0 && dy == -1 && dz == 0)
            return deltaY * current.getFlat(1);

        if (dx == 0 && dy == 0 && dz == -1)
            return deltaZ * current.getFlat(2);

        return 0.0;
    }

    @Override
    protected double maxEventRate(State state) {
        double x = state.getFlat(0);
        double y = state.getFlat(1);
        double z = state.getFlat(2);

        return Math.max(1.0, Math.max(
                alpha * x * y,
                Math.max(
                        betaX * z,
                        Math.max(
                                betaY * z,
                                Math.max(
                                        deltaX * x,
                                        Math.max(deltaY * y, deltaZ * z)
                                )
                        )
                )
        ));
    }

    @Override
    protected int channelCount(State state) {
        return 6;
    }
}
