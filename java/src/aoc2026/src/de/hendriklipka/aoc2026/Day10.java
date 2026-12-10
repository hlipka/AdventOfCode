package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.CharMatrix;
import de.hendriklipka.aoc.matrix.IntMatrix;
import de.hendriklipka.aoc.search.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Day10 extends AocPuzzle
{
    public static void main(String[] args)
    {
        new Day10().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        final List<List<String>> blocks = data.getStringBlocks();
        final List<CharMatrix> regions = blocks.stream().map(this::getRegion).toList();
        return regions.stream().mapToLong(this::solveRegion).reduce(1L, (l1, l2)-> l1 * l2);
    }

    private long solveRegion(final CharMatrix region)
    {
        int sum=0;
        IntMatrix paths=new IntMatrix(region.rows(), region.cols(), 0);
        for (Position p: region.allMatchingPositions('@'))
        {
            sum+=findPath(region, paths, p);
        }
        return sum;
    }

    private int findPath(final CharMatrix region, final IntMatrix paths, final Position p)
    {
        Position target=null;
        List<Pair<Integer, Position>> remaining=new ArrayList<>();
        remaining.add(Pair.of(1, p.updated(Direction.UP)));
        remaining.add(Pair.of(1, p.updated(Direction.DOWN)));
        remaining.add(Pair.of(1, p.updated(Direction.LEFT)));
        remaining.add(Pair.of(1, p.updated(Direction.RIGHT)));
        while (!remaining.isEmpty())
        {
            Pair<Integer, Position> next= remaining.getFirst();
            remaining.removeFirst();
            int length=next.getLeft();
            Position nextPos=next.getRight();
            // blocked
            if (paths.at(nextPos)!=0 && paths.at(nextPos)<=length)
                continue;
            if (region.at(nextPos)=='S')
            {
                target=nextPos;
                paths.set(nextPos, length);
                continue;
            }
            if (region.at(nextPos)!='.')
                continue;
            // already visited and cheaper
            paths.set(nextPos, length);
            remaining.add(Pair.of(length+1, nextPos.updated(Direction.UP)));
            remaining.add(Pair.of(length+1, nextPos.updated(Direction.DOWN)));
            remaining.add(Pair.of(length+1, nextPos.updated(Direction.LEFT)));
            remaining.add(Pair.of(length+1, nextPos.updated(Direction.RIGHT)));
        }

        return paths.at(target);
    }

    private CharMatrix getRegion(final List<String> block)
    {
        List<List<Character>> lines=block.stream().map(Day10::getChars).toList();
        return new CharMatrix(lines, '#');
    }

    private static @NonNull List<Character> getChars(final String l)
    {
        final List<Character> result=new ArrayList<>();
        for (char c : l.toCharArray())
        {
            result.add(c);
        }
        return result;
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        final List<List<String>> blocks = data.getStringBlocks();
        final List<CharMatrix> regions = blocks.stream().map(this::getRegion).toList();
        return regions.stream().mapToLong(this::solveRegion2).reduce(1L, (l1, l2)-> l1 * l2);
    }

    private long solveRegion2(final CharMatrix region)
    {
        long start=System.currentTimeMillis();
        final RegionWorld world = new RegionWorld(region);
        // potential improvement for BFS: when we find a new minimal cost, prune the priority queue and the memoization map
        // (remove all entries which would never be considered again because they are too costly - saves memory)
        BestFirstSearch<RegionWorld, RegionState> search=new BestFirstSearch<>(world);
        search.search();
        final long cost = world.getCost();
        System.out.println("solved for "+cost+" steps");
        long end=System.currentTimeMillis();
        System.out.println("took "+(end-start)+"ms");
        return cost;
    }

    private static class RegionWorld implements SearchWorld<RegionState>
    {
        private final CharMatrix _region;
        private final List<Position> shelters;

        private long _bestCost=100000000L;

        public RegionWorld(final CharMatrix region)
        {
            _region=region;
            shelters=_region.allMatchingPositions('S');
            // clean up the shelters, we know the position
            shelters.forEach(p->_region.set(p,'.'));
        }

        @Override
        public RegionState getFirstState()
        {
            final List<Position> robots=_region.allMatchingPositions('@');
            // clean up the robots, we know the position
            robots.forEach(p->_region.set(p,'.'));
            return new RegionState(_region, robots, shelters,0);
        }

        @Override
        public List<RegionState> calculateNextStates(final RegionState currentState)
        {
            return Arrays.stream(Direction.values()).map(currentState::moveRobots).collect(Collectors.toList());
        }

        @Override
        public boolean reachedTarget(final RegionState currentState)
        {
            // we know that the orders of shelters and robots line up
            for (int i=0;i<shelters.size();i++)
            {
                if (!shelters.get(i).equals(currentState._robots.get(i)))
                    return false;
            }
            if ( (currentState._steps <= _bestCost))
            {
                _bestCost=currentState._steps;
            }
            return true;
        }

        @Override
        public boolean canPruneBranch(final RegionState currentState)
        {
            return currentState._steps > _bestCost;
        }

        @Override
        public Comparator<RegionState> getComparator()
        {
            return Comparator.comparingLong(RegionState::getTotalDistance);
        }

        public long getCost()
        {
            return _bestCost;
        }
    }

    private static class RegionState implements SearchState
    {
        private final List<Position> _robots;
        private final List<Position> _shelters;
        private final Long _steps;
        private final CharMatrix _region;
        private final long _distance;

        public RegionState(final CharMatrix region, final List<Position> robots, final List<Position> shelters, final long steps)
        {
            _steps = steps;
            _region=region;
            _robots=robots;
            _shelters=shelters;
            // this is for the heuristic: total best steps for all robots + the current steps give a lower bound of the cost
            // improvement: use A* from part 1 to fill in the map with the actual distances, giving a better heuristic
            _distance=IntStream.range(0, _robots.size()).map(i -> _robots.get(i).dist(_shelters.get(i))).sum()+steps;
        }

        @Override
        public String calculateStateKey()
        {
            return StringUtils.join(_robots.stream().map(p->p.row+"-"+p.col).toList(),"|");
        }

        @Override
        public boolean betterThan(final Object otherCost)
        {
            return _steps < (long)otherCost;
        }

        @Override
        public Object getCurrentCost()
        {
            return _steps;
        }

        public long getTotalDistance()
        {
            return _distance;
        }

        RegionState moveRobots(Direction dir)
        {
            List<Position> newState=new ArrayList<>();
            // can we move?
            _robots.forEach(current ->
            {
                Position moved = current.updated(dir);
                if (_region.at(moved) == '.')
                {
                    newState.add(moved);
                }
                else
                {
                    newState.add(current);
                }
            });
            return new RegionState(_region, newState, _shelters, _steps + 1);
        }
    }
}
