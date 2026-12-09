package de.hendriklipka.aoc2026;


import de.hendriklipka.aoc.AocPuzzle;
import de.hendriklipka.aoc.Direction;
import de.hendriklipka.aoc.Position;
import de.hendriklipka.aoc.matrix.CharMatrix;

import java.io.IOException;
import java.util.Arrays;

public class Day09 extends AocPuzzle
{
    private static final char[] TILES={'-','|','7','L','F','J'};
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
        while(true)
        {
            if (!(boolean) grid.allPositions().stream().map(p -> replacePosition(grid, p)).reduce(false, (a, b) -> a || b))
            {
                break;
            }
        }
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
        final boolean canReplace = checkReplacement(grid, p, c);
        int replaceCount=0;
        for (char t: TILES)
        {
            if (checkReplacement(grid, p, t))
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

    private boolean checkReplacement(final CharMatrix grid, final Position p, final char c)
    {
        return switch (c)
        {
            case '-' -> checkHori(grid, p);
            case '|' -> checkVert(grid, p);
            case 'F' -> checkF(grid, p);
            case 'J' -> checkJ(grid, p);
            case 'L' -> checkL(grid, p);
            case '7' -> check7(grid, p);
            default -> false;
        };
    }


    private boolean checkHori(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
        if (cUp=='|') return false;
        if (cUp=='7') return false;
        if (cUp=='F') return false;
        if (cDown=='|') return false;
        if (cDown=='L') return false;
        if (cDown=='J') return false;
        if (cLeft!='-' && cLeft!='F' && cLeft!='L' && cLeft!='.') return false;
        if (cRight!='-' && cRight!='J' && cRight!='7' && cRight!='.') return false;
        return true;
    }

    private boolean checkVert(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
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

    private boolean checkF(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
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

    private boolean checkJ(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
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

    private boolean checkL(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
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

    private boolean check7(final CharMatrix grid, final Position p)
    {
        char cUp=grid.at(p.updated(Direction.UP));
        char cDown=grid.at(p.updated(Direction.DOWN));
        char cLeft=grid.at(p.updated(Direction.LEFT));
        char cRight=grid.at(p.updated(Direction.RIGHT));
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

    @Override
    protected Object solvePartB() throws IOException
    {
        return data.getLines();
    }
}
