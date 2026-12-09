package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.CharMatrix;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day09 extends AocPuzzle
{
    private static final char[] TILES={'J','7','L','F', '-','|'};
    public static void main(String[] args)
    {
        new Day09().doPuzzle(args);
    }

    @Override
    protected Object solvePartA() throws IOException
    {
        CharMatrix grid=data.getLinesAsCharMatrix('#');
        fillInGrid(grid);
        if (isExample)
        {
            grid.print();
        }
        return calculateCost(grid);
    }

    @Override
    protected Object solvePartB() throws IOException
    {
        CharMatrix grid=data.getLinesAsCharMatrix('#');
        // fill in all tiles we can to get some starting data (it also reduces the number of damaged tiles)
        fillInGrid(grid);
        CharMatrix solution=solveGrid(grid, new Position(0,0), Direction.RIGHT);
        if (null==solution)
        {
            return "No solution found!";
        }
        return calculateCost(solution);
    }

    private CharMatrix solveGrid(final CharMatrix grid, final Position current, final Direction direction)
    {
        // from the top left corner, follow the traces to the first damaged tiles
        // null means we are at the starting position (it either ends there or at a damaged tile)

        Position next = current.updated(direction);
        Direction currentDir=direction;
        // TODO potential improvement: check all existing paths first and store that they exist (since they are pre-filled, they will not change), and then we
        // can fast-track these movements
        while (true)
        {
            // are we back at the start?
            if (next.row == 0 && next.col == 0)
                // find out whether we have solved the loop or not
            {
                System.out.println("found a loop");
                return grid.allMatchingPositions('.').isEmpty() ? grid : null;
            }

            final char c = grid.at(next);
            // follow the trace until we find a damaged tile
            // do this inline so we do not eat stack for this
            if (c=='.')
                break;
            currentDir = getNextDir(c, currentDir, next);
            next=next.updated(currentDir);
        }

        // TODO potential improvement: first find islands of connected damaged tiles, and find all possible fillings for them. Store these, and they will
        // create potential connections between the fast tracks we stored above (each loose end will only have a single entry into a damaged tile)
        // TODO we also might just detect the possible pairs of connections, and with that find out what the actual loop is
        //  (probably both go together)

        // we are here when we found a damaged tile for which we need to check what to do
        // we try all feasible tiles for this tile, and go from there
        // since we started at the top left, and have a single trace connected to it, we know that this will never create a second trace loop
        final char cUp = grid.at(next.updated(Direction.UP));
        final char cDown = grid.at(next.updated(Direction.DOWN));
        final char cLeft = grid.at(next.updated(Direction.LEFT));
        final char cRight = grid.at(next.updated(Direction.RIGHT));
        for (char t: TILES)
        {
            if (checkReplacement(t, cUp, cDown, cLeft, cRight))
            {
                grid.set(next, t);
                // if we can solve the grid with this, we are done
                CharMatrix result=solveGrid(grid, next, getNextDir(t, currentDir, next));
                if(null!=result)
                {
                    return result;
                }
            }
        }
        // reset the state of the grid once we are done
        grid.set(next, '.');
        // nothing solved this in the current state
        return null;
    }

    // we stepped onto 'pos' in 'dir, and the tile here is 'c' - what is the new direction we need to go?
    private static Direction getNextDir(final char c, Direction dir, final Position pos)
    {
        switch (c)
        {
            case '|': return dir;
            case '-': return dir;
            case 'L': if (dir == Direction.DOWN) return Direction.RIGHT; else return Direction.UP;
            case '7': if (dir == Direction.UP) return Direction.LEFT; else return Direction.DOWN;
            case 'F': if (dir == Direction.UP) return Direction.RIGHT; else return Direction.DOWN;
            case 'J': if (dir == Direction.DOWN) return Direction.LEFT; else return Direction.UP;
            default: throw new IllegalStateException("at " + pos + ", facing " + dir + ", invalid tile: " + c);
        }
    }

    private long calculateCost(final CharMatrix grid)
    {
        return grid.allPositions().stream().mapToLong(p -> getPositionCost(grid, p)).sum();
    }

    private static long getPositionCost(final CharMatrix grid, final Position p)
    {
        long factor= 1 + p.row + 1000L * p.col;
        return factor * switch(grid.at(p))
        {
           case '|'->2;
           case '-'->3;
           case 'F'->5;
           case '7'->7;
           case 'L'->11;
           case 'J'->13;
           default -> 0;
        };
    }

    private void fillInGrid(final CharMatrix grid)
    {
        int count=0;
        while(true)
        {
            count++;
            if (!(boolean) grid.allPositions().stream().map(p -> replacePosition(grid, p)).reduce(false, (a, b) -> a || b))
            {
                break;
            }
        }
        System.out.println(count);
    }

    private boolean replacePosition(final CharMatrix grid, final Position p)
    {
        // already taken
        if (grid.at(p) != '.')
            return false;
        // more than 2 obstructions, this is a dead end;
        final int obstructions = obstructions(grid, p);
        if (obstructions > 2)
            return false;
        // 3 or more unknown neighbors, so we cannot decide
        final int unknown=unknown(grid, p);
        if (unknown>2)
            return false;
        // 2 obstructions -> we should be able to find something here
        if (obstructions==2)
        {
            return replaceWithTwoObs(grid, p);
        }
        // check what else we could add here
        // we have at most 1 obstruction next to us
        for (char t: TILES)
        {
            if (canAdd(grid, p, t))
                return true;
        }
        return false;
    }

    private boolean replaceWithTwoObs(final CharMatrix grid, final Position p)
    {
        if (grid.at(p.updated(Direction.UP)) == '#')
        {
            if (grid.at(p.updated(Direction.DOWN)) == '#')
            {
                return canAdd(grid, p, '-');
            }
            if (grid.at(p.updated(Direction.RIGHT)) == '#')
            {
                return canAdd(grid, p, '7');
            }
            return canAdd(grid, p, 'F'); // must be LEFT
        }
        else if (grid.at(p.updated(Direction.RIGHT)) == '#')
        {
            if (grid.at(p.updated(Direction.DOWN)) == '#')
            {
                return canAdd(grid, p, 'J');
            }
            return canAdd(grid, p, '|'); // must be LEFT

        }
        else // must be DOWN+LEFT now
        {
            return canAdd(grid, p, 'L'); // must be LEFT
        }
    }

    private boolean canAdd(final CharMatrix grid, final Position p, final char c)
    {
        final char cUp = grid.at(p.updated(Direction.UP));
        final char cDown = grid.at(p.updated(Direction.DOWN));
        final char cLeft = grid.at(p.updated(Direction.LEFT));
        final char cRight = grid.at(p.updated(Direction.RIGHT));
        final boolean canReplace = checkReplacement(c, cUp, cDown, cLeft, cRight);
        int replaceCount=0;
        for (char t: TILES)
        {
            if (checkReplacement(t, cUp, cDown, cLeft,
                    cRight))
            {
                replaceCount++;
            }
        }
        if (canReplace && replaceCount==1)
        {
            grid.set(p, c);
            return true;
        }
        return false;
    }

    private boolean checkReplacement(final char c, final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        return switch (c)
        {
            case '-' -> checkHori(cUp, cDown, cLeft, cRight);
            case '|' -> checkVert(cUp, cDown, cLeft, cRight);
            case 'F' -> checkF(cUp, cDown, cLeft, cRight);
            case 'J' -> checkJ(cUp, cDown, cLeft, cRight);
            case 'L' -> checkL(cUp, cDown, cLeft, cRight);
            case '7' -> check7(cUp, cDown, cLeft, cRight);
            default -> false;
        };
    }


    private boolean checkHori(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp == '|') return false;
        if (cUp == '7') return false;
        if (cUp == 'F') return false;
        if (cDown == '|') return false;
        if (cDown == 'L') return false;
        if (cDown == 'J') return false;
        if (cLeft != '-' && cLeft != 'F' && cLeft != 'L' && cLeft != '.') return false;
        if (cRight != '-' && cRight != 'J' && cRight != '7' && cRight != '.') return false;
        return true;
    }

    private boolean checkVert(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        return true;
    }

    private boolean checkF(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp=='|') return false;
        if (cUp=='7') return false;
        if (cUp=='F') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight!='-' && cRight!='J' && cRight!='7' && cRight!='.') return false;
        return true;
    }

    private boolean checkJ(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cDown=='|') return false;
        if (cDown=='L') return false;
        if (cDown=='J') return false;
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        if (cLeft!='-' && cLeft!='F' && cLeft!='L' && cLeft!='.') return false;
        return true;
    }

    private boolean checkL(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cDown=='|') return false;
        if (cDown=='L') return false;
        if (cDown=='J') return false;
        if (cUp!='|' && cUp!='7' && cUp!='F' && cUp!='.') return false;
        if (cLeft=='-') return false;
        if (cLeft=='F') return false;
        if (cLeft=='L') return false;
        if (cRight!='-' && cRight!='J' && cRight!='7' && cRight!='.') return false;
        return true;
    }

    private boolean check7(final char cUp, final char cDown, final char cLeft, final char cRight)
    {
        if (cUp=='|') return false;
        if (cUp=='7') return false;
        if (cUp=='F') return false;
        if (cDown!='|' && cDown!='L' && cDown!='J' && cDown!='.') return false;
        if (cRight=='-') return false;
        if (cRight=='7') return false;
        if (cRight=='J') return false;
        if (cLeft!='-' && cLeft!='F' && cLeft!='L' && cLeft!='.') return false;
        return true;
    }

    private static boolean isTrace(final CharMatrix grid, final Position p)
    {
        char c=grid.at(p);
        return (c!='#' && c!='.');
    }

    private int obstructions(final CharMatrix grid, final Position p)
    {
        return (int) Arrays.stream(Direction.values()).filter(d -> grid.at(p.updated(d)) == '#').count();
    }

    private int unknown(final CharMatrix grid, final Position p)
    {
        return (int) Arrays.stream(Direction.values()).filter(d -> grid.at(p.updated(d)) == '.').count();
    }
}
