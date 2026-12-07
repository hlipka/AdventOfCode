package de.hendriklipka.aoc2026;


import com.microsoft.z3.*;
import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Position;

import java.io.IOException;
import java.util.*;

public class Day07 extends AocPuzzle
{
    private Map<String, ThingRule> things;

    public static void main(String[] args)
    {
        new Day07().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        things = new HashMap<>();
        data.getLines().stream().map(this::parseLine).forEach(t -> things.put(t.getName(), t));
        final Position p = getThing("SHOVEL").getPosition();
        return p.getX() + "," + p.getY();
    }

    private ThingRule parseLine(final String l)
    {
        String[] parts = l.split(" ", 2);
        if (parts[1].startsWith("is at "))
            return new At(parts[0], parts[1].substring(6));
        if (parts[1].startsWith("is between "))
            return new Between(parts[0], parts[1].substring(11));
        return new Relative(parts[0], parts[1].substring(3));
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        if (isExample)
            return "--";

        List<ThingRule> rules=new ArrayList<>(data.getLines().stream().map(this::parseLine).toList());
        Map<String, String> cfg = new HashMap<>();
        cfg.put("model", "true");
        try (Context ctx = new Context(cfg))
        {
            Solver solver=ctx.mkSolver();

            // loop through all rules, and also their dependents, to create the needed vars
            // variables: THING_r/_c
            Map<String, RealExpr> posVars = new HashMap<>();
            for (ThingRule tr: rules)
            {
                tr.addToSolver(solver, ctx, posVars);
            }

            System.out.println(solver.check());
            Model m=solver.getModel();
            // this is what we need at the end
            RealExpr resultX= getVar(ctx, posVars, "X_x");
            RealExpr resultY= getVar(ctx, posVars, "X_y");
            return m.evaluate(resultX, false)+","+m.evaluate(resultY, false);
        }
    }

    private static RealExpr getVar(final Context ctx, final Map<String, RealExpr> posVars, final String key)
    {
        // use 'real' instead of 'int' - some things are not at integer coordinates
        final RealExpr expr = posVars.get(key);
        if (null==expr)
        {
            RealExpr x = ctx.mkRealConst(key);
            posVars.put(key, x);
            return x;
        }
        return expr;
    }

    private ThingRule getThing(String t)
    {
        final ThingRule thingRule = things.get(t);
        if (null == thingRule)
        {
            throw new IllegalArgumentException("Thing not found for '" + t + "'");
        }
        // if we already know the position, return it directly
        if (thingRule.isKnown())
            return thingRule;
        // if we know the position of that thing, store it directly
        if (thingRule.getPosition() != null)
        {
            System.out.println("calculated " + t);
            ThingRule newThingRule = new At(t, thingRule.getPosition());
            things.put(t, newThingRule);
            return newThingRule;
        }
        return null;
    }

    interface ThingRule
    {
        String getName();

        Position getPosition();

        boolean isKnown();

        void addToSolver(Solver solver, Context ctx, Map<String, RealExpr> posVars);
    }

    static class At implements ThingRule
    {
        private final String name;
        private final Position position;

        At(String name, String line)
        {
            this.name = name;
            final List<Integer> pos = AocParseUtils.splitLineToInts(line, ',');
            position = new Position(pos.get(1), pos.get(0));
        }

        At(String name, Position p)
        {
            this.name = name;
            position = p;
        }

        @Override
        public String getName()
        {
            return name;
        }

        @Override
        public Position getPosition()
        {
            return position;
        }

        @Override
        public boolean isKnown()
        {
            return true;
        }

        @Override
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, RealExpr> posVars)
        {
            RealExpr tx= getVar(ctx, posVars, name + "_x");
            RealExpr ty= getVar(ctx, posVars, name + "_y");
            solver.add(ctx.mkEq(ctx.mkInt(position.getX()), tx));
            solver.add(ctx.mkEq(ctx.mkInt(position.getY()), ty));
        }
    }

    class Relative implements ThingRule
    {
        private final String name;
        private final int yDiff, xDiff;
        private final String other;

        Relative(String name, String line)
        {
            this.name = name;
            final List<String> ofs = AocParseUtils.parsePartsFromString(line, "(.+),(.+) from (.+)");
            xDiff = Integer.parseInt(ofs.get(0));
            yDiff = Integer.parseInt(ofs.get(1));
            other = ofs.get(2);
        }

        @Override
        public String getName()
        {
            return name;
        }

        @Override
        public Position getPosition()
        {
            final ThingRule thingRule = getThing(other);
            if (null == thingRule)
            {
                return null;
            }
            final Position position = thingRule.getPosition();
            if (position == null)
            {
                return null;
            }
            return position.updated(yDiff, xDiff);
        }

        @Override
        public boolean isKnown()
        {
            return false;
        }

        @Override
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, RealExpr> posVars)
        {
            RealExpr tx= getVar(ctx, posVars, name + "_x");
            RealExpr ty= getVar(ctx, posVars, name + "_y");
            RealExpr ox= getVar(ctx, posVars, other + "_x");
            RealExpr oy= getVar(ctx, posVars, other + "_y");
            solver.add(ctx.mkEq(ctx.mkAdd(ox, ctx.mkInt(xDiff)), tx));
            solver.add(ctx.mkEq(ctx.mkAdd(oy, ctx.mkInt(yDiff)), ty));
        }
    }

    class Between implements ThingRule
    {
        private final String name;
        private final String t1, t2;

        Between(String name, String line)
        {
            this.name = name;
            final List<String> other = AocParseUtils.parsePartsFromString(line, "(.+) and (.+)");
            t1 = other.get(0);
            t2 = other.get(1);
        }

        @Override
        public String getName()
        {
            return name;
        }

        @Override
        public Position getPosition()
        {
            ThingRule o1 = getThing(t1);
            ThingRule o2 = getThing(t2);
            if (null == o1 || null == o2)
                return null;
            final Position p1 = o1.getPosition();
            final Position p2 = o2.getPosition();
            if (null == p1 || null == p2)
                return null;
            return new Position((p1.getY() + p2.getY()) / 2, (p1.getX() + p2.getX()) / 2);
        }

        @Override
        public boolean isKnown()
        {
            return false;
        }

        @Override
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, RealExpr> posVars)
        {
            RealExpr tx= getVar(ctx, posVars, name + "_x");
            RealExpr ty= getVar(ctx, posVars, name + "_y");
            RealExpr o1x= getVar(ctx, posVars, t1 + "_x");
            RealExpr o1y= getVar(ctx, posVars, t1 + "_y");
            RealExpr o2x= getVar(ctx, posVars, t2 + "_x");
            RealExpr o2y= getVar(ctx, posVars, t2 + "_y");
            // tx=(o1x+o2x)/2 - express as tx*2=o1x+o2x to avoid rounding issues
            solver.add(ctx.mkEq(ctx.mkAdd(o1x, o2x), ctx.mkMul(tx, ctx.mkInt(2))));
            solver.add(ctx.mkEq(ctx.mkAdd(o1y, o2y), ctx.mkMul(ty, ctx.mkInt(2))));
        }
    }
}
