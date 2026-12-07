package de.hendriklipka.aoc2026;


import com.microsoft.z3.Context;
import com.microsoft.z3.IntExpr;
import com.microsoft.z3.Model;
import com.microsoft.z3.Solver;
import de.hendriklipka.aoc.AocParseUtils;
import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Position;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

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
        return p.col + "," + p.row;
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
            Map<String, IntExpr> posVars = new HashMap<>();
            /*
            for (ThingRule rule : rules)
            {
                String tn=rule.getName();
                IntExpr x = ctx.mkIntConst(tn+"_x");
                IntExpr y = ctx.mkIntConst(tn+"_y");
                posVars.put(tn+"_x", x);
                posVars.put(tn+"_y", y);
            }
*/
            for (ThingRule tr: rules)
            {
                tr.addToSolver(solver, ctx, posVars);
            }

            System.out.println(solver.check());
            Model m=solver.getModel();
            // this is what we need at the end
            IntExpr resultX= getVar(ctx, posVars, "X_x");
            IntExpr resultY= getVar(ctx, posVars, "X_y");
            // 19762,17653 is wrong
            // 19771,17651 also
            // 19760,17655 also
            return m.evaluate(resultX, true)+","+m.evaluate(resultY, true);
        }
    }

    private static IntExpr getVar(final Context ctx, final Map<String, IntExpr> posVars, final String key)
    {
        final IntExpr expr = posVars.get(key);
        if (null==expr)
        {
            IntExpr x = ctx.mkIntConst(key);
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

        void addToSolver(Solver solver, Context ctx, Map<String, IntExpr> posVars);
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
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, IntExpr> posVars)
        {
            IntExpr tx= getVar(ctx, posVars, name + "_x");
            IntExpr ty= getVar(ctx, posVars, name + "_y");
            solver.add(ctx.mkEq(ctx.mkInt(position.col), tx));
            solver.add(ctx.mkEq(ctx.mkInt(position.row), ty));
        }
    }

    class Relative implements ThingRule
    {
        private final String name;
        private final int rowDiff, colDiff;
        private final String other;

        Relative(String name, String line)
        {
            this.name = name;
            final List<String> ofs = AocParseUtils.parsePartsFromString(line, "(.+),(.+) from (.+)");
            colDiff = Integer.parseInt(ofs.get(0));
            rowDiff = Integer.parseInt(ofs.get(1));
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
            return position.updated(rowDiff, colDiff);
        }

        @Override
        public boolean isKnown()
        {
            return false;
        }

        @Override
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, IntExpr> posVars)
        {
            IntExpr tx= getVar(ctx, posVars, name + "_x");
            IntExpr ty= getVar(ctx, posVars, name + "_y");
            IntExpr ox= getVar(ctx, posVars, other + "_x");
            IntExpr oy= getVar(ctx, posVars, other + "_y");
            solver.add(ctx.mkEq(ctx.mkAdd(ox, ctx.mkInt(colDiff)), tx));
            solver.add(ctx.mkEq(ctx.mkAdd(oy, ctx.mkInt(rowDiff)), ty));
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
            t1 = other.get(1);
            t2 = other.get(0);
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
            return new Position((p1.row + p2.row) / 2, (p1.col + p2.col) / 2);
        }

        @Override
        public boolean isKnown()
        {
            return false;
        }

        @Override
        public void addToSolver(final Solver solver, final Context ctx, final Map<String, IntExpr> posVars)
        {
            IntExpr tx= getVar(ctx, posVars, name + "_x");
            IntExpr ty= getVar(ctx, posVars, name + "_y");
            IntExpr o1x= getVar(ctx, posVars, t1 + "_x");
            IntExpr o1y= getVar(ctx, posVars, t1 + "_y");
            IntExpr o2x= getVar(ctx, posVars, t2 + "_x");
            IntExpr o2y= getVar(ctx, posVars, t2 + "_y");
            // tx=(o1x+o2x)/2
            solver.add(ctx.mkEq(ctx.mkDiv(ctx.mkAdd(o1x, o2x), ctx.mkInt(2)), tx));
            solver.add(ctx.mkEq(ctx.mkDiv(ctx.mkAdd(o1y, o2y), ctx.mkInt(2)), ty));
        }

    }

}
